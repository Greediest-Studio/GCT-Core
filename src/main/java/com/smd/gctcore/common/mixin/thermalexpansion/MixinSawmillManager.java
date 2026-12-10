package com.smd.gctcore.common.mixin.thermalexpansion;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.world.World;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * {@code SawmillManager.initialize()} probes every {@code logWood} variant in a 1-slot crafting grid
 * via {@code ItemHelper.getCraftingResult(inv, null)}, scanning all ~20,000+ registered recipes on
 * every log (~2.6s). Pre-filtering {@code CraftingManager.REGISTRY} once to recipes that can match a
 * single non-empty slot preserves identical results in exact registration order at a fraction of the cost.
 */
@Pseudo
@Mixin(targets = "cofh.thermalexpansion.util.managers.machine.SawmillManager", remap = false)
public abstract class MixinSawmillManager {

    @Unique
    private static List<IRecipe> gctcore$singleInputRecipes;

    @Inject(method = "initialize()V", at = @At("HEAD"))
    private static void gctcore$buildSingleInputRecipeList(CallbackInfo ci) {
        List<IRecipe> candidates = new ArrayList<>();
        for (IRecipe recipe : CraftingManager.REGISTRY) {
            if (gctcore$canMatchSingleItem(recipe)) {
                candidates.add(recipe);
            }
        }
        gctcore$singleInputRecipes = candidates;
    }

    @Redirect(
            method = "initialize()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcofh/core/util/helpers/ItemHelper;getCraftingResult(Lnet/minecraft/inventory/InventoryCrafting;Lnet/minecraft/world/World;)Lnet/minecraft/item/ItemStack;",
                    remap = false
            )
    )
    private static ItemStack gctcore$fastGetCraftingResult(InventoryCrafting inv, World world) {
        List<IRecipe> candidates = gctcore$singleInputRecipes;
        if (candidates == null) {
            return CraftingManager.findMatchingResult(inv, world);
        }
        for (int i = 0, size = candidates.size(); i < size; i++) {
            IRecipe recipe = candidates.get(i);
            if (recipe.matches(inv, world)) {
                return recipe.getCraftingResult(inv);
            }
        }
        return ItemStack.EMPTY;
    }

    @Inject(method = "initialize()V", at = @At("RETURN"))
    private static void gctcore$clearSingleInputRecipeList(CallbackInfo ci) {
        gctcore$singleInputRecipes = null;
    }

    @Unique
    private static boolean gctcore$canMatchSingleItem(IRecipe recipe) {
        Class<?> cls = recipe.getClass();
        if (cls != ShapedRecipes.class && cls != ShapelessRecipes.class
                && cls != ShapedOreRecipe.class && cls != ShapelessOreRecipe.class) {
            return true;
        }
        int required = 0;
        for (Ingredient ingredient : recipe.getIngredients()) {
            if (ingredient != Ingredient.EMPTY && !ingredient.apply(ItemStack.EMPTY)) {
                if (++required > 1) {
                    return false;
                }
            }
        }
        return required == 1;
    }
}
