package com.smd.gctcore.common.optimization;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

/**
 * Single-input crafting lookup used by NuclearCraft's {@code ManufactoryRecipes.addLogRecipes()}.
 * Delegates to {@link SawmillRecipeIndex} so {@code OreIngredient}, {@code RecipeStage}-wrapped
 * recipes, {@code !canFit(1, 1)} multi-slot recipes, and Chisels &amp; Bits dynamic recipes are
 * filtered and bucketed by {@code Item} in exact registration order.
 */
public final class LogRecipeCandidates {
    private final SawmillRecipeIndex index;

    public LogRecipeCandidates(Iterable<IRecipe> recipes) {
        this.index = SawmillRecipeIndex.build(recipes);
    }

    public ItemStack find(InventoryCrafting grid, World world) {
        return this.index.findMatchingResult(grid, world);
    }
}
