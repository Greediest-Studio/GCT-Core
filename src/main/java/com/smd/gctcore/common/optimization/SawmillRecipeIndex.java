package com.smd.gctcore.common.optimization;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreIngredient;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Exact, registration-order-preserving single-input crafting index used during
 * {@code ThermalExpansion}'s {@code SawmillManager.initialize()}.
 *
 * <p>Filters out multi-ingredient recipes (including {@code RecipeStage}-wrapped recipes,
 * {@code CraftTweaker} recipes, and {@code ShapedRecipes}/{@code ShapelessRecipes}/
 * {@code ShapedOreRecipe}/{@code ShapelessOreRecipe} subclasses such as Forestry and EnderIO),
 * and buckets known single-{@code Ingredient}/{@code OreIngredient} recipes by {@link Item}
 * while merging with unindexed fallback recipes in exact {@code CraftingManager.REGISTRY} order.
 */
public final class SawmillRecipeIndex {

    private static final String RECIPE_STAGE_CLASS = "com.blamejared.recipestages.recipes.RecipeStage";
    private static final String CT_SHAPED_CLASS = "crafttweaker.mc1120.recipes.MCRecipeShaped";
    private static final String CT_SHAPELESS_CLASS = "crafttweaker.mc1120.recipes.MCRecipeShapeless";
    private static final String FORESTRY_SHAPED_CLASS = "forestry.core.recipes.ShapedRecipeCustom";
    private static final String EIO_SHAPED_CLASS = "crazypants.enderio.base.config.recipes.ShapedRecipe";
    private static final String EIO_SHAPELESS_CLASS = "crazypants.enderio.base.config.recipes.ShapelessRecipe";
    private static final String CB_BIT_SAW_CLASS = "mod.chiselsandbits.crafting.BitSawCrafting";
    private static final String CB_CHISEL_BLOCK_CLASS = "mod.chiselsandbits.crafting.ChiselBlockCrafting";
    private static final String CB_CHISEL_CLASS = "mod.chiselsandbits.crafting.ChiselCrafting";
    private static final String CB_BAG_DYEING_CLASS = "mod.chiselsandbits.crafting.BagDyeing";
    private static final String CB_MIRROR_CLASS = "mod.chiselsandbits.crafting.MirrorTransferCrafting";
    private static final String CB_NEGATIVE_CLASS = "mod.chiselsandbits.crafting.NegativeInversionCrafting";

    private static volatile boolean recipeStageMethodResolved;
    private static Method recipeStageGetRecipeMethod;

    private static volatile boolean oreIngredientFieldResolved;
    private static Field oreIngredientOresField;

    private final Map<Item, List<IndexedRecipe>> byItem;
    private final List<IndexedRecipe> fallback;

    private SawmillRecipeIndex(Map<Item, List<IndexedRecipe>> byItem, List<IndexedRecipe> fallback) {
        this.byItem = byItem;
        this.fallback = fallback;
    }

    public static SawmillRecipeIndex build() {
        return build(CraftingManager.REGISTRY);
    }

    public static SawmillRecipeIndex build(Iterable<IRecipe> recipes) {
        Map<Item, List<IndexedRecipe>> byItem = new IdentityHashMap<>(512);
        List<IndexedRecipe> fallback = new ArrayList<>(64);
        int order = 0;

        for (IRecipe outer : recipes) {
            IRecipe inner = unwrapRecipe(outer);
            if (inner == null) {
                fallback.add(new IndexedRecipe(order++, outer));
                continue;
            }

            Classification cls = classify(inner);
            if (cls == Classification.IMPOSSIBLE) {
                continue;
            }

            IndexedRecipe entry = new IndexedRecipe(order++, outer);
            if (cls == Classification.INDEXABLE_SINGLE) {
                Ingredient singleIngredient = extractSingleRequiredIngredient(inner);
                if (singleIngredient == null || !tryIndexByItem(byItem, singleIngredient, entry)) {
                    fallback.add(entry);
                }
            } else {
                fallback.add(entry);
            }
        }

        return new SawmillRecipeIndex(byItem, fallback);
    }

    public IRecipe findMatchingRecipe(InventoryCrafting inv, World world) {
        ItemStack single = findSingleNonEmptyStack(inv);
        if (single == null) {
            return CraftingManager.findMatchingRecipe(inv, world);
        }

        List<IndexedRecipe> bucket = this.byItem.get(single.getItem());
        List<IndexedRecipe> fb = this.fallback;
        int bSize = bucket == null ? 0 : bucket.size();
        int fSize = fb.size();
        int bi = 0;
        int fi = 0;

        while (bi < bSize || fi < fSize) {
            IndexedRecipe next;
            if (bi < bSize && (fi >= fSize || bucket.get(bi).order < fb.get(fi).order)) {
                next = bucket.get(bi++);
            } else {
                next = fb.get(fi++);
            }
            if (next.recipe.matches(inv, world)) {
                return next.recipe;
            }
        }
        return null;
    }

    public ItemStack findMatchingResult(InventoryCrafting inv, World world) {
        IRecipe matched = findMatchingRecipe(inv, world);
        return matched != null ? matched.getCraftingResult(inv) : ItemStack.EMPTY;
    }

    private static ItemStack findSingleNonEmptyStack(InventoryCrafting inv) {
        ItemStack found = null;
        int size = inv.getSizeInventory();
        for (int i = 0; i < size; i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (!stack.isEmpty()) {
                if (found != null) {
                    return null;
                }
                found = stack;
            }
        }
        return found;
    }

    private static IRecipe unwrapRecipe(IRecipe recipe) {
        IRecipe current = recipe;
        for (int depth = 0; depth < 4 && current != null; depth++) {
            if (!RECIPE_STAGE_CLASS.equals(current.getClass().getName())) {
                return current;
            }
            Method getter = getRecipeStageGetter(current.getClass());
            if (getter == null) {
                return null;
            }
            try {
                Object inner = getter.invoke(current);
                if (!(inner instanceof IRecipe) || inner == current) {
                    return null;
                }
                current = (IRecipe) inner;
            } catch (Throwable ignored) {
                return null;
            }
        }
        return current;
    }

    private static Method getRecipeStageGetter(Class<?> recipeStageClass) {
        if (!recipeStageMethodResolved) {
            try {
                Method m = recipeStageClass.getMethod("getRecipe");
                m.setAccessible(true);
                recipeStageGetRecipeMethod = m;
            } catch (Throwable ignored) {
                recipeStageGetRecipeMethod = null;
            }
            recipeStageMethodResolved = true;
        }
        return recipeStageGetRecipeMethod;
    }

    private enum Classification {
        IMPOSSIBLE,
        FALLBACK,
        INDEXABLE_SINGLE
    }

    private static Classification classify(IRecipe recipe) {
        Class<?> cls = recipe.getClass();
        String name = cls.getName();

        // Known multi-slot dynamic recipes that can never match a 1-item crafting grid,
        // and whose matches() performs heavy work (e.g. Chisels & Bits VoxelBlob lookups) on every block stack.
        if (CB_BIT_SAW_CLASS.equals(name)
                || CB_CHISEL_BLOCK_CLASS.equals(name)
                || CB_CHISEL_CLASS.equals(name)
                || CB_BAG_DYEING_CLASS.equals(name)
                || CB_MIRROR_CLASS.equals(name)
                || CB_NEGATIVE_CLASS.equals(name)) {
            return Classification.IMPOSSIBLE;
        }

        // Standard IRecipe contract: a recipe that cannot fit in a 1x1 grid cannot match a 1-item input.
        try {
            if (!recipe.canFit(1, 1)) {
                return Classification.IMPOSSIBLE;
            }
        } catch (Throwable ignored) {
            // Fall through conservatively if a custom recipe throws in canFit.
        }

        boolean exactStandard = cls == ShapedRecipes.class
                || cls == ShapelessRecipes.class
                || cls == ShapedOreRecipe.class
                || cls == ShapelessOreRecipe.class;
        boolean knownStandard = exactStandard
                || FORESTRY_SHAPED_CLASS.equals(name)
                || EIO_SHAPED_CLASS.equals(name)
                || EIO_SHAPELESS_CLASS.equals(name);
        boolean craftTweaker = CT_SHAPED_CLASS.equals(name) || CT_SHAPELESS_CLASS.equals(name);
        boolean standardSubclass = !knownStandard && (
                recipe instanceof ShapedRecipes
                        || recipe instanceof ShapelessRecipes
                        || recipe instanceof ShapedOreRecipe
                        || recipe instanceof ShapelessOreRecipe);

        if (!knownStandard && !craftTweaker && !standardSubclass) {
            return Classification.FALLBACK;
        }

        NonNullList<Ingredient> ingredients = recipe.getIngredients();
        if (ingredients == null) {
            return Classification.FALLBACK;
        }
        if (ingredients.isEmpty()) {
            // Known standard & CraftTweaker recipes with empty ingredients cannot match a 1-item grid.
            return (knownStandard || craftTweaker) ? Classification.IMPOSSIBLE : Classification.FALLBACK;
        }

        int required = 0;
        for (int i = 0, len = ingredients.size(); i < len; i++) {
            Ingredient ing = ingredients.get(i);
            if (ing != null && ing != Ingredient.EMPTY && !ing.apply(ItemStack.EMPTY)) {
                if (++required > 1) {
                    return Classification.IMPOSSIBLE;
                }
            }
        }

        if (knownStandard) {
            return required == 1 ? Classification.INDEXABLE_SINGLE : Classification.IMPOSSIBLE;
        }
        if (craftTweaker) {
            return required == 1 ? Classification.FALLBACK : Classification.IMPOSSIBLE;
        }
        // Unknown subclass of Shaped/Shapeless/OreRecipe: required <= 1 kept conservatively in fallback.
        return Classification.FALLBACK;
    }

    private static Ingredient extractSingleRequiredIngredient(IRecipe recipe) {
        NonNullList<Ingredient> ingredients = recipe.getIngredients();
        if (ingredients == null) {
            return null;
        }
        Ingredient found = null;
        for (int i = 0, len = ingredients.size(); i < len; i++) {
            Ingredient ing = ingredients.get(i);
            if (ing != null && ing != Ingredient.EMPTY && !ing.apply(ItemStack.EMPTY)) {
                if (found != null) {
                    return null;
                }
                found = ing;
            }
        }
        return found;
    }

    private static boolean tryIndexByItem(Map<Item, List<IndexedRecipe>> byItem,
                                          Ingredient ingredient,
                                          IndexedRecipe entry) {
        Class<?> cls = ingredient.getClass();
        if (cls == Ingredient.class) {
            ItemStack[] stacks = ingredient.getMatchingStacks();
            if (stacks == null) {
                return false;
            }
            for (int i = 0; i < stacks.length; i++) {
                ItemStack stack = stacks[i];
                if (stack != null && !stack.isEmpty()) {
                    addToBucket(byItem, stack.getItem(), entry);
                }
            }
            return true;
        }

        if (cls == OreIngredient.class) {
            List<ItemStack> ores = getOreIngredientOres((OreIngredient) ingredient);
            if (ores == null) {
                return false;
            }
            for (int i = 0, len = ores.size(); i < len; i++) {
                ItemStack stack = ores.get(i);
                if (stack != null && !stack.isEmpty()) {
                    addToBucket(byItem, stack.getItem(), entry);
                }
            }
            return true;
        }

        return false;
    }

    @SuppressWarnings("unchecked")
    private static List<ItemStack> getOreIngredientOres(OreIngredient ingredient) {
        if (!oreIngredientFieldResolved) {
            try {
                Field f = OreIngredient.class.getDeclaredField("ores");
                f.setAccessible(true);
                oreIngredientOresField = f;
            } catch (Throwable ignored) {
                oreIngredientOresField = null;
            }
            oreIngredientFieldResolved = true;
        }
        if (oreIngredientOresField == null) {
            return null;
        }
        try {
            Object val = oreIngredientOresField.get(ingredient);
            return val instanceof List ? (List<ItemStack>) val : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void addToBucket(Map<Item, List<IndexedRecipe>> byItem, Item item, IndexedRecipe entry) {
        List<IndexedRecipe> list = byItem.get(item);
        if (list == null) {
            list = new ArrayList<>(4);
            byItem.put(item, list);
            list.add(entry);
            return;
        }
        int lastIdx = list.size() - 1;
        if (lastIdx < 0 || list.get(lastIdx).order != entry.order) {
            list.add(entry);
        }
    }

    private static final class IndexedRecipe {
        final int order;
        final IRecipe recipe;

        IndexedRecipe(int order, IRecipe recipe) {
            this.order = order;
            this.recipe = recipe;
        }
    }
}
