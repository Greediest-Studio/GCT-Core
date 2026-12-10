package com.smd.gctcore.common.optimization;

import crafttweaker.api.item.IItemStack;
import crafttweaker.api.liquid.ILiquidStack;
import crafttweaker.api.minecraft.CraftTweakerMC;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Per-map O(1) by-{@link Item} index for ModTweaker's {@code Casting.REMOVED_RECIPES_TABLE}
 * and {@code REMOVED_RECIPES_BASIN}, validated in O(1) via {@link VersionedLinkedHashMap#getVersion()}.
 */
public final class ModTweakerCastingIndex {

    private final Map<IItemStack, ILiquidStack> source;
    private final boolean versioned;
    private final int version;
    private final IdentityHashMap<Item, List<Map.Entry<IItemStack, ILiquidStack>>> byItem;
    private final List<Map.Entry<IItemStack, ILiquidStack>> fallback;

    private ModTweakerCastingIndex(
            Map<IItemStack, ILiquidStack> source,
            boolean versioned,
            int version,
            IdentityHashMap<Item, List<Map.Entry<IItemStack, ILiquidStack>>> byItem,
            List<Map.Entry<IItemStack, ILiquidStack>> fallback
    ) {
        this.source = source;
        this.versioned = versioned;
        this.version = version;
        this.byItem = byItem;
        this.fallback = fallback;
    }

    public boolean matchesSnapshot(Map<IItemStack, ILiquidStack> map) {
        if (map != this.source || !this.versioned) {
            return false;
        }
        return ((VersionedLinkedHashMap<?, ?>) map).getVersion() == this.version;
    }

    public static ModTweakerCastingIndex build(Map<IItemStack, ILiquidStack> map) {
        boolean versioned = map instanceof VersionedLinkedHashMap;
        int version = versioned ? ((VersionedLinkedHashMap<?, ?>) map).getVersion() : 0;
        IdentityHashMap<Item, List<Map.Entry<IItemStack, ILiquidStack>>> byItem =
                new IdentityHashMap<>(Math.max(16, map.size()));
        List<Map.Entry<IItemStack, ILiquidStack>> fallback = new ArrayList<>();
        for (Map.Entry<IItemStack, ILiquidStack> entry : map.entrySet()) {
            IItemStack key = entry.getKey();
            if (key == null) {
                continue;
            }
            Item item = null;
            if ("crafttweaker.mc1120.item.MCItemStack".equals(key.getClass().getName())) {
                Object internal = key.getInternal();
                if (internal instanceof ItemStack) {
                    ItemStack stack = (ItemStack) internal;
                    if (!stack.isEmpty()) {
                        item = stack.getItem();
                    }
                }
            }
            if (item != null) {
                byItem.computeIfAbsent(item, k -> new ArrayList<>(2)).add(entry);
            } else {
                fallback.add(entry);
            }
        }
        return new ModTweakerCastingIndex(map, versioned, version, byItem, fallback);
    }

    public boolean shouldCancel(ItemStack result, FluidStack recipeFluid) {
        List<Map.Entry<IItemStack, ILiquidStack>> bucket = this.byItem.get(result.getItem());
        if ((bucket == null || bucket.isEmpty()) && this.fallback.isEmpty()) {
            return false;
        }
        IItemStack wrapped = CraftTweakerMC.getIItemStackForMatching(result);
        if (wrapped == null) {
            return false;
        }
        if (bucket != null && matchesList(bucket, wrapped, recipeFluid)) {
            return true;
        }
        return !this.fallback.isEmpty() && matchesList(this.fallback, wrapped, recipeFluid);
    }

    private static boolean matchesList(
            List<Map.Entry<IItemStack, ILiquidStack>> list,
            IItemStack wrappedResult,
            FluidStack recipeFluid
    ) {
        for (int i = 0, n = list.size(); i < n; i++) {
            Map.Entry<IItemStack, ILiquidStack> entry = list.get(i);
            IItemStack targetOutput = entry.getKey();
            if (targetOutput == null || !targetOutput.matches(wrappedResult)) {
                continue;
            }
            ILiquidStack targetLiquid = entry.getValue();
            if (targetLiquid == null) {
                return true;
            }
            if (recipeFluid != null && targetLiquid.getInternal() instanceof FluidStack
                    && recipeFluid.isFluidEqual((FluidStack) targetLiquid.getInternal())) {
                return true;
            }
        }
        return false;
    }
}
