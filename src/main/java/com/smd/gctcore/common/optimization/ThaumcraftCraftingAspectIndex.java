package com.smd.gctcore.common.optimization;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe immutable snapshot indexing {@link CraftingManager#REGISTRY} by output
 * {@code (Item, normalizedMeta)} for Thaumcraft aspect derivation, invalidated in O(1)
 * on every recipe registry mutation (add, replace, remove, clear, sync, freeze/unfreeze).
 */
public final class ThaumcraftCraftingAspectIndex {

    private static final AtomicLong VERSION = new AtomicLong();
    private static volatile Object trackedCraftingRegistry;
    private static volatile ThaumcraftCraftingAspectIndex current;
    private static final Object LOCK = new Object();

    private final long version;
    private final int registrySize;
    private final IdentityHashMap<Item, Int2ObjectOpenHashMap<List<IRecipe>>> byItemMeta;

    private ThaumcraftCraftingAspectIndex(
            long version,
            int registrySize,
            IdentityHashMap<Item, Int2ObjectOpenHashMap<List<IRecipe>>> byItemMeta
    ) {
        this.version = version;
        this.registrySize = registrySize;
        this.byItemMeta = byItemMeta;
    }

    public static void invalidate() {
        VERSION.incrementAndGet();
        current = null;
    }

    /** Called by vanilla RegistrySimple/RegistryNamespaced mutation hooks without forcing early CraftingManager clinit. */
    public static void onRegistryMutated(Object registry) {
        if (registry != null && registry == trackedCraftingRegistry) {
            invalidate();
        }
    }

    public static ThaumcraftCraftingAspectIndex getOrBuild() {
        long ver = VERSION.get();
        int size = CraftingManager.REGISTRY.getKeys().size();
        ThaumcraftCraftingAspectIndex idx = current;
        if (idx != null && idx.version == ver && idx.registrySize == size) {
            return idx;
        }
        synchronized (LOCK) {
            ver = VERSION.get();
            size = CraftingManager.REGISTRY.getKeys().size();
            idx = current;
            if (idx != null && idx.version == ver && idx.registrySize == size) {
                return idx;
            }
            trackedCraftingRegistry = CraftingManager.REGISTRY;
            idx = build(ver, size);
            // Only publish if no concurrent mutation bumped VERSION while we were building
            if (VERSION.get() == ver) {
                current = idx;
            }
            return idx;
        }
    }

    public List<IRecipe> get(Item item, int normalizedMeta) {
        Int2ObjectOpenHashMap<List<IRecipe>> byMeta = this.byItemMeta.get(item);
        return byMeta == null ? null : byMeta.get(normalizedMeta);
    }

    private static ThaumcraftCraftingAspectIndex build(long version, int expectedSize) {
        IdentityHashMap<Item, Int2ObjectOpenHashMap<List<IRecipe>>> map =
                new IdentityHashMap<>(Math.max(256, expectedSize / 2));
        for (IRecipe recipe : CraftingManager.REGISTRY) {
            if (recipe == null) {
                continue;
            }
            ItemStack out;
            try {
                out = recipe.getRecipeOutput();
            } catch (Throwable ignored) {
                continue;
            }
            if (out == null || out.isEmpty()) {
                continue;
            }
            Item item = out.getItem();
            if (item == null || Item.getIdFromItem(item) <= 0) {
                continue;
            }
            int meta = out.getItemDamage() == 32767 ? 0 : out.getItemDamage();
            Int2ObjectOpenHashMap<List<IRecipe>> byMeta = map.get(item);
            if (byMeta == null) {
                byMeta = new Int2ObjectOpenHashMap<>(2);
                map.put(item, byMeta);
            }
            List<IRecipe> list = byMeta.get(meta);
            if (list == null) {
                list = new ArrayList<>(2);
                byMeta.put(meta, list);
            }
            list.add(recipe);
        }
        return new ThaumcraftCraftingAspectIndex(version, expectedSize, map);
    }
}
