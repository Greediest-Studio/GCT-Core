package com.smd.gctcore.common.mixin.thaumcraft;

import com.smd.gctcore.common.optimization.ThaumcraftCraftingAspectIndex;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.NonNullList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.crafting.IArcaneRecipe;
import thaumcraft.common.lib.crafting.ThaumcraftCraftingManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Indexes {@code CraftingManager.REGISTRY} by output {@code (Item, normalizedMeta)} for
 * {@link ThaumcraftCraftingManager#generateTagsFromCraftingRecipes(ItemStack, ArrayList)},
 * using {@code @Inject(HEAD)} to stay 100% compatible with ThaumicSpeedup's {@code @Redirect}.
 */
@Mixin(value = ThaumcraftCraftingManager.class, remap = false)
public abstract class MixinThaumcraftCraftingManager {

    @Shadow
    private static AspectList getAspectsFromIngredients(
            NonNullList<Ingredient> nonNullList,
            ItemStack recipeOut,
            IRecipe recipe,
            ArrayList<String> history
    ) {
        throw new AssertionError();
    }

    @Inject(
            method = "generateTagsFromCraftingRecipes",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void gctcore$indexedCraftingAspectLookup(
            ItemStack stack,
            ArrayList<String> history,
            CallbackInfoReturnable<AspectList> cir
    ) {
        if (stack == null || stack.isEmpty()) {
            cir.setReturnValue(null);
            return;
        }
        Item targetItem = stack.getItem();
        if (targetItem == null) {
            cir.setReturnValue(null);
            return;
        }

        ThaumcraftCraftingAspectIndex index = ThaumcraftCraftingAspectIndex.getOrBuild();
        int targetMeta = stack.getItemDamage() == 32767 ? 0 : stack.getItemDamage();
        List<IRecipe> matchingRecipes = index.get(targetItem, targetMeta);
        if (matchingRecipes == null || matchingRecipes.isEmpty()) {
            cir.setReturnValue(null);
            return;
        }

        AspectList ret = null;
        int value = Integer.MAX_VALUE;
        for (int i = 0, n = matchingRecipes.size(); i < n; i++) {
            IRecipe recipe = matchingRecipes.get(i);
            ItemStack recipeOut = recipe.getRecipeOutput();
            if (recipeOut == null || recipeOut.isEmpty() || recipeOut.getItem() != targetItem) {
                continue;
            }
            int outMeta = recipeOut.getItemDamage() == 32767 ? 0 : recipeOut.getItemDamage();
            if (outMeta != targetMeta) {
                continue;
            }
            try {
                AspectList ph = getAspectsFromIngredients(recipe.getIngredients(), recipeOut, recipe, history);
                if (recipe instanceof IArcaneRecipe) {
                    IArcaneRecipe ar = (IArcaneRecipe) recipe;
                    if (ar.getVis() > 0) {
                        ph.add(Aspect.MAGIC, (int) (Math.sqrt(1 + ar.getVis() / 2) / (float) recipeOut.getCount()));
                    }
                }
                for (Aspect as : ph.copy().getAspects()) {
                    if (ph.getAmount(as) <= 0) {
                        ph.remove(as);
                    }
                }
                int visSize = ph.visSize();
                if (visSize < value && visSize > 0) {
                    ret = ph;
                    value = visSize;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        cir.setReturnValue(ret);
    }
}
