package com.smd.gctcore.common.optimization;

import com.smd.gctcore.common.mixin.tconstruct.AccessorTinkerRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import slimeknights.mantle.util.RecipeMatch;
import slimeknights.tconstruct.common.config.Config;
import slimeknights.tconstruct.library.TinkerRegistry;
import slimeknights.tconstruct.library.materials.Material;
import slimeknights.tconstruct.library.smeltery.Cast;
import slimeknights.tconstruct.library.smeltery.CastingRecipe;
import slimeknights.tconstruct.library.smeltery.ICastingRecipe;
import slimeknights.tconstruct.library.smeltery.MeltingRecipe;
import slimeknights.tconstruct.library.tinkering.MaterialItem;
import slimeknights.tconstruct.library.tools.IToolPart;
import slimeknights.tconstruct.library.tools.Shard;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Optimizes Tinkers' Construct tool-part melting and casting recipe registration:
 * <ol>
 *   <li>Consolidates N_materials x N_parts x N_castFluids cast-creation recipes into one
 *       {@link ToolPartCastRecipeMatch}-backed {@link CastingRecipe} per {@code (part, cast, fluid)}.</li>
 *   <li>Pools immutable cast {@link ItemStack}s + {@link SingleItemNbtRecipeMatch}es across all materials.</li>
 *   <li>Shares the freshly created tool-part {@link ItemStack} across melting, gold-cast, and clay-cast recipes
 *       and interns tagless {@link FluidStack}s for casting recipes.</li>
 *   <li>Releases all registration-only pools on {@code FMLLoadCompleteEvent}, retaining only the compact
 *       runtime material ID sets queried by {@link ToolPartCastRecipeMatch}.</li>
 * </ol>
 */
public final class TinkerRecipeMemoryOptimizer {

    private static final String TAG_MATERIAL = "Material";

    // Runtime sets queried by ToolPartCastRecipeMatch.matchesSingle() after startup.
    private static final Set<String> INTEGRATED_MATERIAL_IDS = ConcurrentHashMap.newKeySet();
    private static final Set<String> CONSOLIDATED_SHARD_MATERIAL_IDS = ConcurrentHashMap.newKeySet();

    // Startup-only registration pools cleared in clearRegistrationCaches() on FMLLoadCompleteEvent.
    private static final Map<CastKey, PooledCast> CAST_POOL = new HashMap<>();
    private static final Map<CustomCastKey, SingleItemNbtRecipeMatch> CUSTOM_CAST_MATCH_POOL = new HashMap<>();
    private static final Map<PartMatchKey, ToolPartCastRecipeMatch> PART_CAST_MATCHES = new HashMap<>();
    private static final Set<CastCreationKey> REGISTERED_CAST_CREATIONS = new HashSet<>();
    private static final Map<FluidAmountKey, FluidStack> FLUID_POOL = new HashMap<>();

    private TinkerRecipeMemoryOptimizer() {}

    public static void clearRegistrationCaches() {
        CAST_POOL.clear();
        CUSTOM_CAST_MATCH_POOL.clear();
        PART_CAST_MATCHES.clear();
        REGISTERED_CAST_CREATIONS.clear();
        FLUID_POOL.clear();
    }

    public static void registerToolpartMeltingCastingOptimized(Material material) {
        if (material == null) {
            return;
        }
        String materialId = material.identifier;
        if (materialId != null) {
            INTEGRATED_MATERIAL_IDS.add(materialId);
        }

        Fluid fluid = material.getFluid();
        boolean fluidAllowedForTableHelper = fluid != null && !isFluidIgnored(fluid);

        for (IToolPart toolPart : TinkerRegistry.getToolParts()) {
            if (!toolPart.canBeCasted() || !toolPart.canUseMaterial(material) || !(toolPart instanceof MaterialItem)) {
                continue;
            }

            ItemStack stack = toolPart.getItemstackWithMaterial(material);
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            Item partItem = stack.getItem();
            int cost = toolPart.getCost();
            PooledCast goldCast = getOrCreatePartCast(TinkerSmeltery.cast, partItem);

            FluidStack fluidStack = fluid != null ? internFluid(fluid, cost) : null;
            if (fluid != null) {
                // MeltingRecipe.<init> copies output internally, but passing fluidStack avoids the extra
                // temporary FluidStack allocation inside MeltingRecipe(RecipeMatch, Fluid).
                TinkerRegistry.registerMelting(
                        new MeltingRecipe(SingleItemNbtRecipeMatch.ofOwned(stack, cost), fluidStack));
                if (fluidAllowedForTableHelper) {
                    TinkerRegistry.registerTableCasting(new CastingRecipe(
                            stack,
                            goldCast.match,
                            fluidStack,
                            CastingRecipe.calcCooldownTime(fluid, cost),
                            false,
                            false));
                }
            }

            boolean standardPart = isStandardMaterialStack(stack, partItem, materialId);
            if (standardPart) {
                ToolPartCastRecipeMatch partMatch = getOrCreatePartCastMatch(
                        partItem, toolPart, false, INTEGRATED_MATERIAL_IDS, stack, materialId);
                registerConsolidatedCastCreations(
                        goldCast.stack, partItem, false, partMatch, TinkerSmeltery.castCreationFluids);
            } else {
                SingleItemNbtRecipeMatch fallbackMatch = SingleItemNbtRecipeMatch.ofOwned(stack, 1);
                for (FluidStack fs : TinkerSmeltery.castCreationFluids) {
                    TinkerRegistry.registerTableCasting(
                            new CastingRecipe(goldCast.stack, fallbackMatch, fs, true, true));
                }
            }

            if (!Config.claycasts) {
                continue;
            }

            PooledCast clayCast = getOrCreatePartCast(TinkerSmeltery.clayCast, partItem);
            if (fluid != null) {
                TinkerRegistry.registerTableCasting(new CastingRecipe(
                        stack,
                        clayCast.match,
                        fluidStack,
                        CastingRecipe.calcCooldownTime(fluid, cost),
                        true,
                        false));
            }
            if (standardPart) {
                ToolPartCastRecipeMatch partMatch = getOrCreatePartCastMatch(
                        partItem, toolPart, false, INTEGRATED_MATERIAL_IDS, stack, materialId);
                registerConsolidatedCastCreations(
                        clayCast.stack, partItem, false, partMatch, TinkerSmeltery.clayCreationFluids);
            } else {
                SingleItemNbtRecipeMatch fallbackMatch = SingleItemNbtRecipeMatch.ofOwned(stack, 1);
                for (FluidStack fs : TinkerSmeltery.clayCreationFluids) {
                    TinkerRegistry.registerTableCasting(
                            new CastingRecipe(clayCast.stack, fallbackMatch, fs, true, true));
                }
            }
        }

        if (TinkerSmeltery.castShard != null) {
            ItemStack shardStack = TinkerRegistry.getShard(material);
            Shard shardItem = TinkerRegistry.getShard();
            if (shardStack != null && !shardStack.isEmpty() && shardItem != null) {
                int cost = shardItem.getCost();
                SingleItemNbtRecipeMatch castShardMatch = internCustomCastMatch(TinkerSmeltery.castShard);

                if (fluid != null) {
                    FluidStack fluidStack = internFluid(fluid, cost);
                    TinkerRegistry.registerMelting(
                            new MeltingRecipe(SingleItemNbtRecipeMatch.ofOwned(shardStack, cost), fluidStack));
                    if (fluidAllowedForTableHelper) {
                        TinkerRegistry.registerTableCasting(new CastingRecipe(
                                shardStack,
                                castShardMatch,
                                fluidStack,
                                CastingRecipe.calcCooldownTime(fluid, cost),
                                false,
                                false));
                    }
                }

                if (isStandardMaterialStack(shardStack, shardItem, materialId)) {
                    CONSOLIDATED_SHARD_MATERIAL_IDS.add(materialId);
                    ToolPartCastRecipeMatch shardMatch = getOrCreatePartCastMatch(
                            shardItem, shardItem, true, CONSOLIDATED_SHARD_MATERIAL_IDS, shardStack, materialId);
                    registerConsolidatedCastCreations(
                            TinkerSmeltery.castShard, shardItem, true, shardMatch, TinkerSmeltery.castCreationFluids);
                } else {
                    SingleItemNbtRecipeMatch fallbackMatch = SingleItemNbtRecipeMatch.ofOwned(shardStack, 1);
                    for (FluidStack fs : TinkerSmeltery.castCreationFluids) {
                        TinkerRegistry.registerTableCasting(
                                new CastingRecipe(TinkerSmeltery.castShard, fallbackMatch, fs, true, true));
                    }
                }
            }
        }
    }

    /**
     * Pools {@code RecipeMatch.ofNBT(cast)} calls for static custom casts (ingot/nugget/plate/gear/shard).
     */
    public static RecipeMatch internOredictCastMatch(ItemStack castStack) {
        if (castStack == null || castStack.isEmpty()) {
            return RecipeMatch.ofNBT(castStack);
        }
        return internCustomCastMatch(castStack);
    }

    public static FluidStack internFluid(Fluid fluid, int amount) {
        if (fluid == null) {
            return null;
        }
        FluidAmountKey key = new FluidAmountKey(fluid, amount);
        FluidStack existing = FLUID_POOL.get(key);
        if (existing == null) {
            existing = new FluidStack(fluid, amount);
            FLUID_POOL.put(key, existing);
        }
        return existing;
    }

    public static boolean isStandardMaterialStack(ItemStack stack, Item expectedItem, String materialId) {
        if (stack == null || stack.isEmpty() || materialId == null || materialId.isEmpty()) {
            return false;
        }
        if (stack.getItem() != expectedItem || stack.getMetadata() != 0) {
            return false;
        }
        NBTTagCompound tag = stack.getTagCompound();
        return tag != null
                && tag.getSize() == 1
                && tag.hasKey(TAG_MATERIAL, Constants.NBT.TAG_STRING)
                && materialId.equals(tag.getString(TAG_MATERIAL));
    }

    private static PooledCast getOrCreatePartCast(Item castItem, Item partItem) {
        CastKey key = new CastKey(castItem, partItem);
        PooledCast existing = CAST_POOL.get(key);
        if (existing != null) {
            return existing;
        }
        ItemStack castStack = new ItemStack(castItem);
        Cast.setTagForPart(castStack, partItem);
        PooledCast created = new PooledCast(castStack, SingleItemNbtRecipeMatch.ofOwned(castStack, 1));
        CAST_POOL.put(key, created);
        return created;
    }

    private static SingleItemNbtRecipeMatch internCustomCastMatch(ItemStack castStack) {
        CustomCastKey key = new CustomCastKey(castStack.getItem(), castStack.getMetadata(), castStack.getTagCompound());
        SingleItemNbtRecipeMatch existing = CUSTOM_CAST_MATCH_POOL.get(key);
        if (existing != null) {
            return existing;
        }
        SingleItemNbtRecipeMatch created = SingleItemNbtRecipeMatch.ofCopy(castStack, 1);
        CUSTOM_CAST_MATCH_POOL.put(key, created);
        return created;
    }

    private static ToolPartCastRecipeMatch getOrCreatePartCastMatch(
            Item partItem,
            IToolPart toolPart,
            boolean shardMode,
            Set<String> allowedMaterialIds,
            ItemStack sampleStack,
            String materialId) {
        PartMatchKey key = new PartMatchKey(partItem, shardMode);
        ToolPartCastRecipeMatch existing = PART_CAST_MATCHES.get(key);
        if (existing != null) {
            existing.considerRepresentative(sampleStack, materialId);
            return existing;
        }
        ToolPartCastRecipeMatch created = new ToolPartCastRecipeMatch(
                partItem, toolPart, shardMode, allowedMaterialIds, sampleStack, materialId);
        PART_CAST_MATCHES.put(key, created);
        return created;
    }

    private static void registerConsolidatedCastCreations(
            ItemStack castOutput,
            Item partItem,
            boolean shardMode,
            ToolPartCastRecipeMatch partMatch,
            List<FluidStack> fluids) {
        List<ICastingRecipe> tableRegistry = AccessorTinkerRegistry.gctcore$getTableCastRegistry();
        for (FluidStack fs : fluids) {
            if (fs == null || fs.getFluid() == null) {
                continue;
            }
            CastCreationKey key = new CastCreationKey(
                    castOutput.getItem(),
                    castOutput.getMetadata(),
                    partItem,
                    shardMode,
                    fs.getFluid(),
                    fs.amount,
                    fs.tag);
            if (REGISTERED_CAST_CREATIONS.contains(key)) {
                continue;
            }
            int before = tableRegistry.size();
            TinkerRegistry.registerTableCasting(new CastingRecipe(castOutput, partMatch, fs, true, true));
            if (tableRegistry.size() > before) {
                REGISTERED_CAST_CREATIONS.add(key);
            }
        }
    }

    private static boolean isFluidIgnored(Fluid fluid) {
        String[] ignored = Config.fluidIgnore;
        if (ignored == null || ignored.length == 0) {
            return false;
        }
        String name = fluid.getName();
        for (String s : ignored) {
            if (s != null && s.equals(name)) {
                return true;
            }
        }
        return false;
    }

    private static final class PooledCast {
        final ItemStack stack;
        final SingleItemNbtRecipeMatch match;

        PooledCast(ItemStack stack, SingleItemNbtRecipeMatch match) {
            this.stack = stack;
            this.match = match;
        }
    }

    private static final class CastKey {
        final Item castItem;
        final Item partItem;

        CastKey(Item castItem, Item partItem) {
            this.castItem = castItem;
            this.partItem = partItem;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CastKey)) return false;
            CastKey other = (CastKey) o;
            return this.castItem == other.castItem && this.partItem == other.partItem;
        }

        @Override
        public int hashCode() {
            return 31 * System.identityHashCode(this.castItem) + System.identityHashCode(this.partItem);
        }
    }

    private static final class CustomCastKey {
        final Item item;
        final int meta;
        final NBTTagCompound tag;

        CustomCastKey(Item item, int meta, NBTTagCompound tag) {
            this.item = item;
            this.meta = meta;
            this.tag = tag == null ? null : tag.copy();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CustomCastKey)) return false;
            CustomCastKey other = (CustomCastKey) o;
            return this.item == other.item && this.meta == other.meta && Objects.equals(this.tag, other.tag);
        }

        @Override
        public int hashCode() {
            int h = System.identityHashCode(this.item);
            h = 31 * h + this.meta;
            h = 31 * h + (this.tag != null ? this.tag.hashCode() : 0);
            return h;
        }
    }

    private static final class PartMatchKey {
        final Item partItem;
        final boolean shardMode;

        PartMatchKey(Item partItem, boolean shardMode) {
            this.partItem = partItem;
            this.shardMode = shardMode;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof PartMatchKey)) return false;
            PartMatchKey other = (PartMatchKey) o;
            return this.partItem == other.partItem && this.shardMode == other.shardMode;
        }

        @Override
        public int hashCode() {
            return 31 * System.identityHashCode(this.partItem) + (this.shardMode ? 1 : 0);
        }
    }

    private static final class CastCreationKey {
        final Item castItem;
        final int castMeta;
        final Item partItem;
        final boolean shardMode;
        final Fluid fluid;
        final int amount;
        final NBTTagCompound fluidTag;

        CastCreationKey(
                Item castItem,
                int castMeta,
                Item partItem,
                boolean shardMode,
                Fluid fluid,
                int amount,
                NBTTagCompound fluidTag) {
            this.castItem = castItem;
            this.castMeta = castMeta;
            this.partItem = partItem;
            this.shardMode = shardMode;
            this.fluid = fluid;
            this.amount = amount;
            this.fluidTag = fluidTag == null ? null : fluidTag.copy();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CastCreationKey)) return false;
            CastCreationKey other = (CastCreationKey) o;
            return this.castItem == other.castItem
                    && this.castMeta == other.castMeta
                    && this.partItem == other.partItem
                    && this.shardMode == other.shardMode
                    && this.fluid == other.fluid
                    && this.amount == other.amount
                    && Objects.equals(this.fluidTag, other.fluidTag);
        }

        @Override
        public int hashCode() {
            int h = System.identityHashCode(this.castItem);
            h = 31 * h + this.castMeta;
            h = 31 * h + System.identityHashCode(this.partItem);
            h = 31 * h + (this.shardMode ? 1 : 0);
            h = 31 * h + System.identityHashCode(this.fluid);
            h = 31 * h + this.amount;
            h = 31 * h + (this.fluidTag != null ? this.fluidTag.hashCode() : 0);
            return h;
        }
    }

    private static final class FluidAmountKey {
        final Fluid fluid;
        final int amount;

        FluidAmountKey(Fluid fluid, int amount) {
            this.fluid = fluid;
            this.amount = amount;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof FluidAmountKey)) return false;
            FluidAmountKey other = (FluidAmountKey) o;
            return this.fluid == other.fluid && this.amount == other.amount;
        }

        @Override
        public int hashCode() {
            return 31 * System.identityHashCode(this.fluid) + this.amount;
        }
    }
}
