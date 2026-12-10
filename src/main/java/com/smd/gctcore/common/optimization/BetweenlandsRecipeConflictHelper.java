package com.smd.gctcore.common.optimization;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.smd.gctcore.common.mixin.vanilla.AccessorOreIngredient;
import com.smd.gctcore.common.mixin.vanilla.IngredientInvoker;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.crafting.IShapedRecipe;
import net.minecraftforge.oredict.OreIngredient;
import net.minecraftforge.registries.IForgeRegistry;
import thebetweenlands.common.TheBetweenlands;
import thebetweenlands.common.config.BetweenlandsConfig;
import thebetweenlands.common.recipe.ShapelessOverrideDummyRecipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Helper for TheBetweenlands {@code RecipeRegistry.overrideConflictingRecipes} conflict indexing.
 * Lives outside the mixin package so inner helper classes can be loaded normally at runtime.
 */
public final class BetweenlandsRecipeConflictHelper {

    private BetweenlandsRecipeConflictHelper() {
    }

    public static void overrideConflictingRecipes(IForgeRegistry<IRecipe> registry) {
        boolean overrideVanilla = BetweenlandsConfig.GENERAL.overrideConflictingVanillaRecipes;
        boolean overrideAny = BetweenlandsConfig.GENERAL.overrideAnyConflictingRecipes;
        if (!overrideVanilla && !overrideAny) {
            return;
        }
        boolean debug = BetweenlandsConfig.DEBUG.debugRecipeOverrides;
        if (debug) {
            TheBetweenlands.logger.info("Searching recipe conflicts:");
        }

        Int2ObjectOpenHashMap<List<BlRecipeEntry>> blBySize = new Int2ObjectOpenHashMap<>();
        List<IRecipe> otherRecipes = new ArrayList<>();

        for (IRecipe recipe : registry) {
            ResourceLocation regName = recipe.getRegistryName();
            if (regName != null && "thebetweenlands".equals(regName.getNamespace())) {
                if (!recipe.isDynamic()) {
                    BlRecipeEntry entry = BlRecipeEntry.create(recipe);
                    List<BlRecipeEntry> bucket = blBySize.get(entry.size);
                    if (bucket == null) {
                        bucket = new ArrayList<>();
                        blBySize.put(entry.size, bucket);
                    }
                    bucket.add(entry);
                }
            } else {
                otherRecipes.add(recipe);
            }
        }

        if (blBySize.isEmpty()) {
            return;
        }

        Multimap<IRecipe, ResourceLocation> toReplace = HashMultimap.create();

        for (int oi = 0, on = otherRecipes.size(); oi < on; oi++) {
            IRecipe other = otherRecipes.get(oi);
            if (other.isDynamic()) {
                continue;
            }
            if (!overrideAny && !(overrideVanilla && other.getRegistryName() != null
                    && "minecraft".equals(other.getRegistryName().getNamespace()))) {
                continue;
            }

            NonNullList<Ingredient> otherIngs = other.getIngredients();
            int size = otherIngs.size();
            List<BlRecipeEntry> candidates = blBySize.get(size);
            if (candidates == null || candidates.isEmpty()) {
                continue;
            }

            IShapedRecipe shapedOther = other instanceof IShapedRecipe ? (IShapedRecipe) other : null;
            int otherWidth = shapedOther != null ? shapedOther.getRecipeWidth() : 0;
            int otherHeight = shapedOther != null ? shapedOther.getRecipeHeight() : 0;

            Ingredient[] otherArr = new Ingredient[size];
            boolean[] otherEmpty = new boolean[size];
            Item[] otherSingleItem = new Item[size];
            long otherEmptyMask = 0L;
            long otherExactEmptyMask = 0L;

            for (int i = 0; i < size; i++) {
                Ingredient ing = otherIngs.get(i);
                otherArr[i] = ing;
                if (ing == Ingredient.EMPTY) {
                    otherEmpty[i] = true;
                    if (i < 64) {
                        otherEmptyMask |= (1L << i);
                        otherExactEmptyMask |= (1L << i);
                    }
                } else {
                    ItemStack[] matching = ing.getMatchingStacks();
                    if (matching.length == 0) {
                        otherEmpty[i] = true;
                        if (i < 64) {
                            otherEmptyMask |= (1L << i);
                        }
                    } else {
                        otherSingleItem[i] = extractProvablySingleItem(ing);
                    }
                }
            }

            for (int ciIdx = 0, cn = candidates.size(); ciIdx < cn; ciIdx++) {
                BlRecipeEntry bl = candidates.get(ciIdx);
                if ((bl.emptyMask & ~otherEmptyMask) != 0L) {
                    continue;
                }
                if ((bl.onlyNonEmptyStackMask & otherExactEmptyMask) != 0L) {
                    continue;
                }
                if (bl.shaped != null && shapedOther != null) {
                    boolean widthHeightOk = (bl.width >= otherWidth && size <= otherWidth)
                            || (bl.width == otherWidth && bl.height <= otherHeight);
                    if (!widthHeightOk) {
                        continue;
                    }
                }
                boolean rejected = false;
                for (int i = 0; i < size; i++) {
                    Item req = otherSingleItem[i];
                    if (req != null && !bl.slotContainsItem(i, req)) {
                        rejected = true;
                        break;
                    }
                }
                if (rejected) {
                    continue;
                }
                boolean matches = true;
                for (int i = 0; i < size; i++) {
                    if (bl.isEmptySlot[i] && otherEmpty[i]) {
                        continue;
                    }
                    ItemStack[] blStacks = bl.stacks[i];
                    Ingredient otherIng = otherArr[i];
                    boolean slotMatch = false;
                    for (int k = 0; k < blStacks.length; k++) {
                        if (otherIng.apply(blStacks[k])) {
                            slotMatch = true;
                            break;
                        }
                    }
                    if (!slotMatch) {
                        matches = false;
                        break;
                    }
                }
                if (matches) {
                    if (debug) {
                        TheBetweenlands.logger.info(bl.recipe.getRegistryName() + " " + other.getRegistryName());
                    }
                    toReplace.put(bl.recipe, other.getRegistryName());
                }
            }
        }

        if (debug) {
            TheBetweenlands.logger.info("Replacing conflicting recipes:");
        }
        for (Map.Entry<IRecipe, ResourceLocation> entry : toReplace.entries()) {
            IRecipe blRecipe = entry.getKey();
            IRecipe overridden = registry.getValue(entry.getValue());
            IRecipe dummy;
            if (overridden instanceof IShapedRecipe) {
                dummy = new ShapelessOverrideDummyRecipe.ShapedOverrideDummyRecipe(blRecipe, (IShapedRecipe) overridden);
            } else {
                dummy = new ShapelessOverrideDummyRecipe(blRecipe, overridden);
            }
            dummy.setRegistryName(overridden.getRegistryName());
            registry.register(dummy);
            if (debug) {
                TheBetweenlands.logger.info(blRecipe.getRegistryName() + " -> " + overridden.getRegistryName());
            }
        }
    }

    /**
     * Infers a single required {@link Item} strictly from the raw backing collection that
     * {@code apply(ItemStack)} iterates (never from {@code getMatchingStacks()}, which expands
     * wildcard stacks via creative sub-items and can omit valid wildcard items).
     */
    private static Item extractProvablySingleItem(Ingredient ing) {
        if (ing.getClass() == Ingredient.class && ing instanceof IngredientInvoker) {
            ItemStack[] raw = ((IngredientInvoker) (Object) ing).gctcore$getRawMatchingStacks();
            if (raw == null || raw.length == 0) {
                return null;
            }
            Item single = null;
            for (int k = 0; k < raw.length; k++) {
                ItemStack ms = raw[k];
                if (ms == null || ms.isEmpty()) {
                    return null;
                }
                Item it = ms.getItem();
                if (single == null) {
                    single = it;
                } else if (single != it) {
                    return null;
                }
            }
            return single;
        }
        if (ing.getClass() == OreIngredient.class && ing instanceof AccessorOreIngredient) {
            NonNullList<ItemStack> raw = ((AccessorOreIngredient) (Object) ing).gctcore$getRawOres();
            if (raw == null || raw.isEmpty()) {
                return null;
            }
            Item single = null;
            for (int k = 0, n = raw.size(); k < n; k++) {
                ItemStack ms = raw.get(k);
                if (ms == null || ms.isEmpty()) {
                    return null;
                }
                Item it = ms.getItem();
                if (single == null) {
                    single = it;
                } else if (single != it) {
                    return null;
                }
            }
            return single;
        }
        return null;
    }

    private static final class BlRecipeEntry {
        final IRecipe recipe;
        final IShapedRecipe shaped;
        final int width;
        final int height;
        final int size;
        final ItemStack[][] stacks;
        final boolean[] isEmptySlot;
        final long emptyMask;
        final long onlyNonEmptyStackMask;
        final Item[] singleItem;
        final Set<Item>[] multiItems;

        private BlRecipeEntry(
                IRecipe recipe,
                IShapedRecipe shaped,
                int size,
                ItemStack[][] stacks,
                boolean[] isEmptySlot,
                long emptyMask,
                long onlyNonEmptyStackMask,
                Item[] singleItem,
                Set<Item>[] multiItems
        ) {
            this.recipe = recipe;
            this.shaped = shaped;
            this.width = shaped != null ? shaped.getRecipeWidth() : 0;
            this.height = shaped != null ? shaped.getRecipeHeight() : 0;
            this.size = size;
            this.stacks = stacks;
            this.isEmptySlot = isEmptySlot;
            this.emptyMask = emptyMask;
            this.onlyNonEmptyStackMask = onlyNonEmptyStackMask;
            this.singleItem = singleItem;
            this.multiItems = multiItems;
        }

        boolean slotContainsItem(int slot, Item item) {
            Item single = this.singleItem[slot];
            if (single != null) {
                return single == item;
            }
            Set<Item> set = this.multiItems[slot];
            return set != null && set.contains(item);
        }

        @SuppressWarnings("unchecked")
        static BlRecipeEntry create(IRecipe recipe) {
            NonNullList<Ingredient> ings = recipe.getIngredients();
            int size = ings.size();
            ItemStack[][] stacks = new ItemStack[size][];
            boolean[] isEmptySlot = new boolean[size];
            Item[] singleItem = new Item[size];
            Set<Item>[] multiItems = new Set[size];
            long emptyMask = 0L;
            long onlyNonEmptyStackMask = 0L;

            for (int i = 0; i < size; i++) {
                Ingredient ing = ings.get(i);
                ItemStack[] ms = ing.getMatchingStacks();
                stacks[i] = ms;
                if (ms.length == 0) {
                    isEmptySlot[i] = true;
                    if (i < 64) {
                        emptyMask |= (1L << i);
                    }
                } else {
                    boolean allNonEmpty = true;
                    Item first = null;
                    Set<Item> set = null;
                    for (int k = 0; k < ms.length; k++) {
                        ItemStack s = ms[k];
                        if (s == null || s.isEmpty()) {
                            allNonEmpty = false;
                            continue;
                        }
                        Item it = s.getItem();
                        if (first == null) {
                            first = it;
                        } else if (set != null) {
                            set.add(it);
                        } else if (first != it) {
                            set = Collections.newSetFromMap(new IdentityHashMap<>(4));
                            set.add(first);
                            set.add(it);
                        }
                    }
                    if (allNonEmpty && i < 64) {
                        onlyNonEmptyStackMask |= (1L << i);
                    }
                    if (set != null) {
                        multiItems[i] = set;
                    } else if (first != null) {
                        singleItem[i] = first;
                    }
                }
            }
            IShapedRecipe shaped = recipe instanceof IShapedRecipe ? (IShapedRecipe) recipe : null;
            return new BlRecipeEntry(recipe, shaped, size, stacks, isEmptySlot, emptyMask, onlyNonEmptyStackMask, singleItem, multiItems);
        }
    }
}
