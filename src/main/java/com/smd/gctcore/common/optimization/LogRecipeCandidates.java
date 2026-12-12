package com.smd.gctcore.common.optimization;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.world.World;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import java.util.ArrayList;
import java.util.List;

/** One registration pass, with only the first slot occupied. Keep registry order and custom matches. */
public final class LogRecipeCandidates {
    private final List<IRecipe> candidates = new ArrayList<>();

    public LogRecipeCandidates(Iterable<IRecipe> recipes) {
        for (IRecipe recipe : recipes) {
            if (mayMatch(recipe)) candidates.add(recipe);
        }
    }

    private static boolean mayMatch(IRecipe recipe) {
        Class<?> type = recipe.getClass();
        if (type == ShapelessRecipes.class || type == ShapelessOreRecipe.class) {
            return recipe.getIngredients().size() == 1;
        }
        if (type == ShapedRecipes.class || type == ShapedOreRecipe.class) {
            int required = 0;
            for (Ingredient ingredient : recipe.getIngredients()) {
                // Custom ingredients may match empty slots. Never invoke their predicates in the index.
                if (ingredient != Ingredient.EMPTY && ingredient.getClass() == Ingredient.class && ++required > 1) {
                    return false;
                }
            }
        }
        return true;
    }

    public ItemStack find(InventoryCrafting grid, World world) {
        for (IRecipe recipe : candidates) {
            if (recipe.matches(grid, world)) return recipe.getCraftingResult(grid);
        }
        return ItemStack.EMPTY;
    }
}
