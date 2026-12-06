package com.smd.gctcore.common.mixin.mekanism;

import com.smd.gctcore.common.integration.mekanism.FastMinerSearchSession;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import mekanism.api.Chunk3D;
import mekanism.common.content.miner.MinerFilter;
import mekanism.common.content.miner.ThreadMinerSearch;
import mekanism.common.tile.machine.TileEntityDigitalMiner;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.BitSet;
import java.util.Map;

/**
 * Replaces Mekanism CEu's fixed 4096-block/tick per-block Digital Miner search
 * with chunk-section palette snapshots that skip unloaded chunks and empty sections.
 */
@Mixin(value = ThreadMinerSearch.class, remap = false)
public abstract class MixinThreadMinerSearch {

    @Shadow
    @Final
    private TileEntityDigitalMiner tileEntity;

    @Shadow
    @Final
    private Map<Chunk3D, BitSet> oresToMine;

    @Shadow
    @Final
    private Int2ObjectOpenHashMap<MinerFilter> replaceMap;

    @Shadow
    public volatile ThreadMinerSearch.State state;

    @Unique
    private volatile FastMinerSearchSession gct$fastSession;

    @Inject(method = "prepare", at = @At("HEAD"), cancellable = true)
    private void gct$prepareFastSearch(CallbackInfoReturnable<Boolean> cir) {
        if (this.state != ThreadMinerSearch.State.IDLE) {
            cir.setReturnValue(false);
            return;
        }
        World world = this.tileEntity.getWorld();
        if (!(world instanceof WorldServer)) {
            cir.setReturnValue(false);
            return;
        }
        this.gct$fastSession = FastMinerSearchSession.create(this.tileEntity, (WorldServer) world);
        this.state = ThreadMinerSearch.State.SEARCHING;
        cir.setReturnValue(true);
    }

    @Inject(method = "setChunkCache", at = @At("HEAD"), cancellable = true)
    private void gct$setChunkCacheFastSearch(ChunkCache cache, CallbackInfo ci) {
        if (this.state == ThreadMinerSearch.State.IDLE) {
            World world = this.tileEntity.getWorld();
            if (world instanceof WorldServer) {
                this.gct$fastSession = FastMinerSearchSession.create(this.tileEntity, (WorldServer) world);
                this.state = ThreadMinerSearch.State.SEARCHING;
            }
        }
        ci.cancel();
    }

    @Inject(method = "captureSnapshotBatch", at = @At("HEAD"), cancellable = true)
    private void gct$captureFastSnapshot(CallbackInfo ci) {
        FastMinerSearchSession session = this.gct$fastSession;
        if (session != null) {
            session.captureStep((ThreadMinerSearch) (Object) this);
        }
        ci.cancel();
    }

    @Inject(method = "run", at = @At("HEAD"), cancellable = true)
    private void gct$runFastSearch(CallbackInfo ci) {
        FastMinerSearchSession session = this.gct$fastSession;
        if (session != null) {
            try {
                session.runSearch((ThreadMinerSearch) (Object) this, this.oresToMine, this.replaceMap);
            } finally {
                this.gct$fastSession = null;
            }
        }
        ci.cancel();
    }

    @Inject(method = "cancel", at = @At("HEAD"))
    private void gct$cancelFastSearch(CallbackInfo ci) {
        FastMinerSearchSession session = this.gct$fastSession;
        this.gct$fastSession = null;
        if (session != null) {
            session.cancel();
        }
    }
}
