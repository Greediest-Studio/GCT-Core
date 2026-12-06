package com.smd.gctcore.common.integration.mekanism;

import com.smd.gctcore.common.mixin.vanilla.world.AccessorBlockStateContainer;
import com.smd.gctcore.common.mixin.vanilla.world.AccessorBlockStatePaletteHashMap;
import com.smd.gctcore.common.mixin.vanilla.world.AccessorBlockStatePaletteLinear;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import mekanism.api.Chunk3D;
import mekanism.common.Mekanism;
import mekanism.common.MekanismBlocks;
import mekanism.common.content.miner.MinerFilter;
import mekanism.common.content.miner.ThreadMinerSearch;
import mekanism.common.tile.machine.TileEntityDigitalMiner;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.StackUtils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BitArray;
import net.minecraft.util.IntIdentityHashBiMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.BlockStateContainer;
import net.minecraft.world.chunk.BlockStatePaletteHashMap;
import net.minecraft.world.chunk.BlockStatePaletteLinear;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IBlockStatePalette;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraftforge.fluids.IFluidBlock;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * Chunk-section based Digital Miner search session.
 * <p>
 * Replaces per-block {@code World.getBlockState} batching with:
 * <ul>
 *     <li>Skipping unloaded chunks without triggering disk I/O or chunk generation</li>
 *     <li>Skipping empty 16x16x16 {@link ExtendedBlockStorage} sections in O(1)</li>
 *     <li>Time-budgeted (2 ms/tick) main-thread section palette + bit-array snapshots</li>
 *     <li>Worker-thread palette pre-filtering to skip non-matching 16x16x16 sections without unpacking</li>
 * </ul>
 */
public final class FastMinerSearchSession {

    private static final long TICK_CAPTURE_BUDGET_NANOS = 2_000_000L;
    private static final int QUEUE_CAPACITY = 256;
    private static final SectionSnapshot END_MARKER = new SectionSnapshot();

    private final TileEntityDigitalMiner tileEntity;
    private final WorldServer world;
    private final BlockPos minerPos;
    private final int minerX;
    private final int minerY;
    private final int minerZ;
    private final int dimension;
    private final int startX;
    private final int startY;
    private final int startZ;
    private final int diameter;
    private final int diameterSq;
    private final int radius;
    private final int minY;
    private final int maxY;
    private final boolean inverse;
    private final ItemStack inverseReplaceTarget;
    private final List<MinerFilter> filters;
    private final boolean valid;

    private final int minChunkX;
    private final int maxChunkX;
    private final int minChunkZ;
    private final int maxChunkZ;
    private final int minSectionY;
    private final int maxSectionY;

    private final BlockingQueue<SectionSnapshot> queue = new ArrayBlockingQueue<>(QUEUE_CAPACITY);
    private volatile boolean cancelled;

    // Main-thread capture cursor
    private int curChunkX;
    private int curChunkZ;
    private int curSectionY;
    private boolean captureFinished;
    private boolean captureEndQueued;

    private FastMinerSearchSession(TileEntityDigitalMiner tile, WorldServer world) {
        this.tileEntity = tile;
        this.world = world;
        this.minerPos = tile.getPos().toImmutable();
        this.minerX = minerPos.getX();
        this.minerY = minerPos.getY();
        this.minerZ = minerPos.getZ();
        this.dimension = world.provider.getDimension();

        int r = tile.getRadius();
        int loY = tile.minY;
        int hiY = tile.maxY;
        long diamLong = 2L * r + 1L;
        long heightLong = (long) hiY - (long) loY + 1L;
        long startXLong = (long) minerX - (long) r;
        long startZLong = (long) minerZ - (long) r;

        boolean boundsValid = diamLong > 0L && diamLong <= Integer.MAX_VALUE
                && heightLong > 0L && heightLong <= Integer.MAX_VALUE
                && startXLong >= Integer.MIN_VALUE && startXLong <= Integer.MAX_VALUE
                && startZLong >= Integer.MIN_VALUE && startZLong <= Integer.MAX_VALUE
                && startXLong + diamLong <= Integer.MAX_VALUE
                && startZLong + diamLong <= Integer.MAX_VALUE
                && (long) loY + heightLong <= Integer.MAX_VALUE;

        boolean sizeValid = false;
        if (boundsValid) {
            try {
                long total = Math.multiplyExact(Math.multiplyExact(diamLong, diamLong), heightLong);
                sizeValid = total <= Integer.MAX_VALUE;
            } catch (ArithmeticException ignored) {
                sizeValid = false;
            }
        }

        this.valid = boundsValid && sizeValid;
        this.radius = r;
        this.minY = loY;
        this.maxY = hiY;
        this.startX = (int) startXLong;
        this.startY = loY;
        this.startZ = (int) startZLong;
        this.diameter = this.valid ? (int) diamLong : 0;
        this.diameterSq = this.valid ? this.diameter * this.diameter : 0;
        this.inverse = tile.inverse;
        ItemStack replaceTarget = tile.getInverseReplaceTarget();
        this.inverseReplaceTarget = replaceTarget == null ? ItemStack.EMPTY : replaceTarget.copy();

        List<MinerFilter> copiedFilters = new ArrayList<>();
        for (MinerFilter filter : tile.getFilterManager().getEnabledFilters()) {
            copiedFilters.add(filter.clone());
        }
        this.filters = Collections.unmodifiableList(copiedFilters);

        if (this.valid) {
            int endX = this.startX + this.diameter - 1;
            int endZ = this.startZ + this.diameter - 1;
            this.minChunkX = this.startX >> 4;
            this.maxChunkX = endX >> 4;
            this.minChunkZ = this.startZ >> 4;
            this.maxChunkZ = endZ >> 4;
            this.minSectionY = Math.max(0, this.startY >> 4);
            this.maxSectionY = Math.min(15, this.maxY >> 4);
        } else {
            this.minChunkX = 0;
            this.maxChunkX = -1;
            this.minChunkZ = 0;
            this.maxChunkZ = -1;
            this.minSectionY = 0;
            this.maxSectionY = -1;
        }

        this.curChunkX = this.minChunkX;
        this.curChunkZ = this.minChunkZ;
        this.curSectionY = this.minSectionY;
        this.captureFinished = !this.valid || this.minSectionY > this.maxSectionY;
    }

    public static FastMinerSearchSession create(TileEntityDigitalMiner tile, WorldServer world) {
        return new FastMinerSearchSession(tile, world);
    }

    public boolean requiresScan() {
        return inverse || !filters.isEmpty();
    }

    public void cancel() {
        this.cancelled = true;
        this.queue.clear();
        this.queue.offer(END_MARKER);
    }

    /**
     * Called once per server tick on the main thread while searching.
     */
    public void captureStep(ThreadMinerSearch thread) {
        if (cancelled || thread.state != ThreadMinerSearch.State.SEARCHING || !valid || !requiresScan() || captureEndQueued) {
            return;
        }
        if (captureFinished) {
            captureEndQueued = queue.offer(END_MARKER);
            return;
        }

        final long deadline = System.nanoTime() + TICK_CAPTURE_BUDGET_NANOS;
        final BlockPos.MutableBlockPos sectionOrigin = new BlockPos.MutableBlockPos();
        final int endX = startX + diameter - 1;
        final int endZ = startZ + diameter - 1;

        while (curChunkX <= maxChunkX) {
            if (cancelled) {
                return;
            }
            if (queue.remainingCapacity() == 0) {
                return;
            }

            Chunk chunk = world.getChunkProvider().getLoadedChunk(curChunkX, curChunkZ);
            if (chunk != null) {
                ExtendedBlockStorage[] storages = chunk.getBlockStorageArray();
                int maxSy = Math.min(maxSectionY, storages.length - 1);
                int chunkBaseX = curChunkX << 4;
                int chunkBaseZ = curChunkZ << 4;
                int lx0 = Math.max(0, startX - chunkBaseX);
                int lx1 = Math.min(15, endX - chunkBaseX);
                int lz0 = Math.max(0, startZ - chunkBaseZ);
                int lz1 = Math.min(15, endZ - chunkBaseZ);

                while (curSectionY <= maxSy) {
                    if (queue.remainingCapacity() == 0) {
                        return;
                    }
                    ExtendedBlockStorage storage = storages[curSectionY];
                    if (storage != Chunk.NULL_BLOCK_STORAGE && !storage.isEmpty()) {
                        int sectionBaseY = curSectionY << 4;
                        int ly0 = Math.max(0, startY - sectionBaseY);
                        int ly1 = Math.min(15, maxY - sectionBaseY);
                        sectionOrigin.setPos(chunkBaseX + lx0, sectionBaseY + ly0, chunkBaseZ + lz0);

                        SectionSnapshot snapshot = snapshotSection(
                                storage, curChunkX, curChunkZ, curSectionY,
                                lx0, lx1, ly0, ly1, lz0, lz1, sectionOrigin
                        );
                        if (snapshot != null) {
                            if (!queue.offer(snapshot)) {
                                return;
                            }
                        }
                    }
                    curSectionY++;
                    if (System.nanoTime() >= deadline) {
                        return;
                    }
                }
            }

            // Advance to next chunk
            curSectionY = minSectionY;
            curChunkZ++;
            if (curChunkZ > maxChunkZ) {
                curChunkZ = minChunkZ;
                curChunkX++;
            }

            if (System.nanoTime() >= deadline) {
                return;
            }
        }

        captureFinished = true;
        captureEndQueued = queue.offer(END_MARKER);
    }

    @Nullable
    private SectionSnapshot snapshotSection(
            ExtendedBlockStorage storage,
            int cx, int cz, int sy,
            int lx0, int lx1, int ly0, int ly1, int lz0, int lz1,
            BlockPos.MutableBlockPos sectionOrigin
    ) {
        try {
            BlockStateContainer data = storage.getData();
            if (data instanceof AccessorBlockStateContainer) {
                AccessorBlockStateContainer acc = (AccessorBlockStateContainer) data;
                int bits = acc.gctcore$getBits();
                BitArray bitArray = acc.gctcore$getStorage();
                IBlockStatePalette palette = acc.gctcore$getPalette();

                if (bits > 0 && bits <= 8 && bitArray != null && bitArray.size() == 4096) {
                    long[] backing = bitArray.getBackingLongArray();
                    int maxLongIndex = (4095 * bits + bits - 1) >>> 6;
                    if (backing != null && maxLongIndex < backing.length) {
                        IBlockState[] paletteCopy = copyFilteredPalette(palette, sectionOrigin);
                        if (paletteCopy != null) {
                            if (paletteCopy.length == 0) {
                                // All entries in this section are air/liquid/bounding blocks.
                                return null;
                            }
                            return SectionSnapshot.ofPalette(
                                    cx, cz, sy, lx0, lx1, ly0, ly1, lz0, lz1,
                                    bits, backing.clone(), paletteCopy
                            );
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
            // Fall back to direct ExtendedBlockStorage reads for modded palette implementations.
        }

        return snapshotSectionFallback(storage, cx, cz, sy, lx0, lx1, ly0, ly1, lz0, lz1, sectionOrigin);
    }

    /**
     * Copies palette entries and nulls out air/fluid/bounding blocks.
     * Returns {@code null} if the palette type is unsupported (caller should use fallback),
     * or an empty array if every entry in the palette is excluded.
     */
    @Nullable
    private IBlockState[] copyFilteredPalette(IBlockStatePalette palette, BlockPos sectionOrigin) {
        if (palette instanceof BlockStatePaletteLinear && palette instanceof AccessorBlockStatePaletteLinear) {
            AccessorBlockStatePaletteLinear linear = (AccessorBlockStatePaletteLinear) palette;
            IBlockState[] raw = linear.gctcore$getStates();
            int size = Math.min(linear.gctcore$getArraySize(), raw == null ? 0 : raw.length);
            if (size <= 0) {
                return EMPTY_STATES;
            }
            IBlockState[] copy = new IBlockState[size];
            boolean anyCandidate = false;
            for (int i = 0; i < size; i++) {
                IBlockState state = raw[i];
                if (isCandidateState(state, sectionOrigin)) {
                    copy[i] = state;
                    anyCandidate = true;
                }
            }
            return anyCandidate ? copy : EMPTY_STATES;
        }

        if (palette instanceof BlockStatePaletteHashMap && palette instanceof AccessorBlockStatePaletteHashMap) {
            IntIdentityHashBiMap<IBlockState> map = ((AccessorBlockStatePaletteHashMap) palette).gctcore$getStatePaletteMap();
            int size = map == null ? 0 : map.size();
            if (size <= 0) {
                return EMPTY_STATES;
            }
            IBlockState[] copy = new IBlockState[size];
            boolean anyCandidate = false;
            for (int i = 0; i < size; i++) {
                IBlockState state = map.get(i);
                if (isCandidateState(state, sectionOrigin)) {
                    copy[i] = state;
                    anyCandidate = true;
                }
            }
            return anyCandidate ? copy : EMPTY_STATES;
        }

        return null;
    }

    @Nullable
    private SectionSnapshot snapshotSectionFallback(
            ExtendedBlockStorage storage,
            int cx, int cz, int sy,
            int lx0, int lx1, int ly0, int ly1, int lz0, int lz1,
            BlockPos.MutableBlockPos pos
    ) {
        int sizeX = lx1 - lx0 + 1;
        int sizeY = ly1 - ly0 + 1;
        int sizeZ = lz1 - lz0 + 1;
        IBlockState[] dense = new IBlockState[sizeX * sizeY * sizeZ];
        int baseX = cx << 4;
        int baseY = sy << 4;
        int baseZ = cz << 4;
        int idx = 0;
        boolean anyCandidate = false;
        for (int ly = ly0; ly <= ly1; ly++) {
            int wy = baseY + ly;
            for (int lz = lz0; lz <= lz1; lz++) {
                int wz = baseZ + lz;
                for (int lx = lx0; lx <= lx1; lx++) {
                    IBlockState state = storage.get(lx, ly, lz);
                    if (state != null && state.getBlock() != Blocks.AIR) {
                        pos.setPos(baseX + lx, wy, wz);
                        if (isCandidateState(state, pos)) {
                            dense[idx] = state;
                            anyCandidate = true;
                        }
                    }
                    idx++;
                }
            }
        }
        if (!anyCandidate) {
            return null;
        }
        return SectionSnapshot.ofDense(cx, cz, sy, lx0, lx1, ly0, ly1, lz0, lz1, dense);
    }

    private boolean isCandidateState(@Nullable IBlockState state, BlockPos pos) {
        if (state == null) {
            return false;
        }
        Block block = state.getBlock();
        if (block == Blocks.AIR
                || block == MekanismBlocks.BoundingBlock
                || block instanceof BlockLiquid
                || block instanceof IFluidBlock) {
            return false;
        }
        return !block.isAir(state, world, pos);
    }

    /**
     * Runs on the {@link ThreadMinerSearch} background worker thread.
     */
    public void runSearch(
            ThreadMinerSearch thread,
            Map<Chunk3D, BitSet> oresToMine,
            Int2ObjectOpenHashMap<MinerFilter> replaceMap
    ) {
        if (cancelled || thread.isInterrupted()) {
            return;
        }
        if (!valid) {
            Mekanism.logger.error("Digital Miner search region at {} is too large or invalid; aborting search.", minerPos);
            publishResults(thread, oresToMine, replaceMap);
            return;
        }
        if (!requiresScan()) {
            publishResults(thread, oresToMine, replaceMap);
            return;
        }

        StateMatchCache matchCache = new StateMatchCache(inverse, inverseReplaceTarget, filters);
        int foundCount = 0;

        while (!cancelled && !thread.isInterrupted()) {
            SectionSnapshot snapshot;
            try {
                snapshot = queue.take();
            } catch (InterruptedException e) {
                thread.interrupt();
                return;
            }
            if (snapshot == END_MARKER) {
                break;
            }
            if (snapshot.paletteStates != null) {
                foundCount = scanPaletteSection(thread, snapshot, matchCache, oresToMine, replaceMap, foundCount);
            } else if (snapshot.denseStates != null) {
                foundCount = scanDenseSection(thread, snapshot, matchCache, oresToMine, replaceMap, foundCount);
            }
            thread.found = foundCount;
        }

        if (cancelled || thread.isInterrupted()) {
            return;
        }
        thread.found = foundCount;
        publishResults(thread, oresToMine, replaceMap);
    }

    private int scanPaletteSection(
            ThreadMinerSearch thread,
            SectionSnapshot snap,
            StateMatchCache matchCache,
            Map<Chunk3D, BitSet> oresToMine,
            Int2ObjectOpenHashMap<MinerFilter> replaceMap,
            int foundCount
    ) {
        IBlockState[] palette = snap.paletteStates;
        int paletteLen = palette.length;
        boolean[] paletteInclude = new boolean[paletteLen];
        MinerFilter[] paletteFilter = new MinerFilter[paletteLen];
        boolean anyIncluded = false;

        for (int p = 0; p < paletteLen; p++) {
            IBlockState state = palette[p];
            if (state == null) {
                continue;
            }
            StateMatch match = matchCache.get(state);
            if (!match.replacement && (inverse == (match.filter == null))) {
                paletteInclude[p] = true;
                paletteFilter[p] = match.filter;
                anyIncluded = true;
            }
        }

        if (!anyIncluded) {
            // Fast path: no block state in this 16x16x16 section matches the miner filters.
            return foundCount;
        }

        final long[] longs = snap.longs;
        final int bits = snap.bits;
        final long entryMask = (1L << bits) - 1L;
        final int baseX = snap.cx << 4;
        final int baseY = snap.sy << 4;
        final int baseZ = snap.cz << 4;
        final boolean minerInSection = (minerX >> 4) == snap.cx
                && (minerZ >> 4) == snap.cz
                && (minerY >> 4) == snap.sy;
        final int minerLx = minerX & 15;
        final int minerLy = minerY & 15;
        final int minerLz = minerZ & 15;

        BitSet chunkBitSet = null;

        for (int ly = snap.ly0; ly <= snap.ly1; ly++) {
            if (cancelled || thread.isInterrupted()) {
                return foundCount;
            }
            int yIndexBase = ((baseY + ly) - startY) * diameterSq;
            int localYBase = ly << 8;
            boolean minerOnY = minerInSection && ly == minerLy;

            for (int lz = snap.lz0; lz <= snap.lz1; lz++) {
                int yzIndexBase = yIndexBase + ((baseZ + lz) - startZ) * diameter + (baseX - startX);
                int localYZBase = localYBase | (lz << 4);
                boolean minerOnYZ = minerOnY && lz == minerLz;

                for (int lx = snap.lx0; lx <= snap.lx1; lx++) {
                    int localIdx = localYZBase | lx;
                    int bitIndex = localIdx * bits;
                    int startLong = bitIndex >>> 6;
                    int endLong = (bitIndex + bits - 1) >>> 6;
                    int startOffset = bitIndex & 63;
                    int paletteId;
                    if (startLong == endLong) {
                        paletteId = (int) ((longs[startLong] >>> startOffset) & entryMask);
                    } else {
                        paletteId = (int) (((longs[startLong] >>> startOffset) | (longs[endLong] << (64 - startOffset))) & entryMask);
                    }

                    if (paletteId < 0 || paletteId >= paletteLen || !paletteInclude[paletteId]) {
                        continue;
                    }
                    if (minerOnYZ && lx == minerLx) {
                        continue;
                    }

                    int index = yzIndexBase + lx;
                    if (chunkBitSet == null) {
                        chunkBitSet = oresToMine.computeIfAbsent(new Chunk3D(snap.cx, snap.cz, dimension), k -> new BitSet());
                    }
                    chunkBitSet.set(index);
                    MinerFilter filter = paletteFilter[paletteId];
                    if (filter != null) {
                        replaceMap.put(index, filter);
                    }
                    foundCount++;
                }
            }
        }
        return foundCount;
    }

    private int scanDenseSection(
            ThreadMinerSearch thread,
            SectionSnapshot snap,
            StateMatchCache matchCache,
            Map<Chunk3D, BitSet> oresToMine,
            Int2ObjectOpenHashMap<MinerFilter> replaceMap,
            int foundCount
    ) {
        final IBlockState[] dense = snap.denseStates;
        final int baseX = snap.cx << 4;
        final int baseY = snap.sy << 4;
        final int baseZ = snap.cz << 4;
        final boolean minerInSection = (minerX >> 4) == snap.cx
                && (minerZ >> 4) == snap.cz
                && (minerY >> 4) == snap.sy;
        final int minerLx = minerX & 15;
        final int minerLy = minerY & 15;
        final int minerLz = minerZ & 15;

        BitSet chunkBitSet = null;
        int denseIdx = 0;

        for (int ly = snap.ly0; ly <= snap.ly1; ly++) {
            if (cancelled || thread.isInterrupted()) {
                return foundCount;
            }
            int yIndexBase = ((baseY + ly) - startY) * diameterSq;
            boolean minerOnY = minerInSection && ly == minerLy;

            for (int lz = snap.lz0; lz <= snap.lz1; lz++) {
                int yzIndexBase = yIndexBase + ((baseZ + lz) - startZ) * diameter + (baseX - startX);
                boolean minerOnYZ = minerOnY && lz == minerLz;

                for (int lx = snap.lx0; lx <= snap.lx1; lx++) {
                    IBlockState state = dense[denseIdx++];
                    if (state == null) {
                        continue;
                    }
                    if (minerOnYZ && lx == minerLx) {
                        continue;
                    }
                    StateMatch match = matchCache.get(state);
                    if (match.replacement || (inverse != (match.filter == null))) {
                        continue;
                    }
                    int index = yzIndexBase + lx;
                    if (chunkBitSet == null) {
                        chunkBitSet = oresToMine.computeIfAbsent(new Chunk3D(snap.cx, snap.cz, dimension), k -> new BitSet());
                    }
                    chunkBitSet.set(index);
                    if (match.filter != null) {
                        replaceMap.put(index, match.filter);
                    }
                    foundCount++;
                }
            }
        }
        return foundCount;
    }

    private void publishResults(
            ThreadMinerSearch thread,
            Map<Chunk3D, BitSet> oresToMine,
            Int2ObjectOpenHashMap<MinerFilter> replaceMap
    ) {
        queue.clear();
        if (cancelled || thread.isInterrupted()) {
            return;
        }
        world.addScheduledTask(() -> {
            if (cancelled || thread.isInterrupted() || tileEntity.isInvalid() || tileEntity.searcher != thread) {
                return;
            }
            if (!matchesTile(tileEntity)) {
                tileEntity.reset();
                return;
            }
            tileEntity.oresToMine = oresToMine;
            tileEntity.replaceMap = replaceMap;
            thread.state = ThreadMinerSearch.State.FINISHED;
            MekanismUtils.saveChunk(tileEntity);
        });
    }

    private boolean matchesTile(TileEntityDigitalMiner tile) {
        if (radius != tile.getRadius()
                || minY != tile.minY
                || maxY != tile.maxY
                || inverse != tile.inverse
                || !ItemStack.areItemStacksEqual(inverseReplaceTarget, tile.getInverseReplaceTarget())) {
            return false;
        }
        List<MinerFilter> enabled = tile.getFilterManager().getEnabledFilters();
        if (filters.size() != enabled.size()) {
            return false;
        }
        for (int i = 0; i < filters.size(); i++) {
            if (!Objects.equals(filters.get(i), enabled.get(i))) {
                return false;
            }
        }
        return true;
    }

    private static final IBlockState[] EMPTY_STATES = new IBlockState[0];

    private static final class SectionSnapshot {
        final int cx;
        final int cz;
        final int sy;
        final int lx0;
        final int lx1;
        final int ly0;
        final int ly1;
        final int lz0;
        final int lz1;
        final int bits;
        @Nullable
        final long[] longs;
        @Nullable
        final IBlockState[] paletteStates;
        @Nullable
        final IBlockState[] denseStates;

        private SectionSnapshot() {
            this.cx = 0;
            this.cz = 0;
            this.sy = 0;
            this.lx0 = 0;
            this.lx1 = -1;
            this.ly0 = 0;
            this.ly1 = -1;
            this.lz0 = 0;
            this.lz1 = -1;
            this.bits = 0;
            this.longs = null;
            this.paletteStates = null;
            this.denseStates = null;
        }

        private SectionSnapshot(
                int cx, int cz, int sy,
                int lx0, int lx1, int ly0, int ly1, int lz0, int lz1,
                int bits, @Nullable long[] longs,
                @Nullable IBlockState[] paletteStates,
                @Nullable IBlockState[] denseStates
        ) {
            this.cx = cx;
            this.cz = cz;
            this.sy = sy;
            this.lx0 = lx0;
            this.lx1 = lx1;
            this.ly0 = ly0;
            this.ly1 = ly1;
            this.lz0 = lz0;
            this.lz1 = lz1;
            this.bits = bits;
            this.longs = longs;
            this.paletteStates = paletteStates;
            this.denseStates = denseStates;
        }

        static SectionSnapshot ofPalette(
                int cx, int cz, int sy,
                int lx0, int lx1, int ly0, int ly1, int lz0, int lz1,
                int bits, long[] longs, IBlockState[] paletteStates
        ) {
            return new SectionSnapshot(cx, cz, sy, lx0, lx1, ly0, ly1, lz0, lz1, bits, longs, paletteStates, null);
        }

        static SectionSnapshot ofDense(
                int cx, int cz, int sy,
                int lx0, int lx1, int ly0, int ly1, int lz0, int lz1,
                IBlockState[] denseStates
        ) {
            return new SectionSnapshot(cx, cz, sy, lx0, lx1, ly0, ly1, lz0, lz1, 0, null, null, denseStates);
        }
    }

    private static final class StateMatch {
        static final StateMatch REPLACEMENT = new StateMatch(null, true);
        static final StateMatch NO_FILTER = new StateMatch(null, false);

        @Nullable
        final MinerFilter filter;
        final boolean replacement;

        StateMatch(@Nullable MinerFilter filter, boolean replacement) {
            this.filter = filter;
            this.replacement = replacement;
        }
    }

    private static final class StateMatchCache {
        private final boolean inverse;
        private final ItemStack inverseReplaceTarget;
        private final List<MinerFilter> filters;
        private final IdentityHashMap<IBlockState, StateMatch> cache = new IdentityHashMap<>(256);

        StateMatchCache(boolean inverse, ItemStack inverseReplaceTarget, List<MinerFilter> filters) {
            this.inverse = inverse;
            this.inverseReplaceTarget = inverseReplaceTarget == null ? ItemStack.EMPTY : inverseReplaceTarget;
            this.filters = filters;
        }

        StateMatch get(IBlockState state) {
            StateMatch cached = cache.get(state);
            if (cached != null) {
                return cached;
            }
            Block block = state.getBlock();
            ItemStack stack = new ItemStack(block, 1, block.getMetaFromState(state));
            StateMatch computed;
            if (isReplacement(stack)) {
                computed = StateMatch.REPLACEMENT;
            } else {
                MinerFilter matched = null;
                for (MinerFilter filter : filters) {
                    if (filter.canFilter(stack)) {
                        matched = filter;
                        break;
                    }
                }
                computed = matched == null ? StateMatch.NO_FILTER : new StateMatch(matched, false);
            }
            cache.put(state, computed);
            return computed;
        }

        private boolean isReplacement(ItemStack stack) {
            if (inverse && !inverseReplaceTarget.isEmpty() && StackUtils.equalsWildcardWithNBT(inverseReplaceTarget, stack)) {
                return true;
            }
            for (MinerFilter filter : filters) {
                if (!filter.replaceStack.isEmpty() && filter.replaceStack.isItemEqual(stack)) {
                    return true;
                }
            }
            return false;
        }
    }
}
