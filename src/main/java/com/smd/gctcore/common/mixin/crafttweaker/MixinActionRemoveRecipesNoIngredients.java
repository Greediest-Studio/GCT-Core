package com.smd.gctcore.common.mixin.crafttweaker;

import crafttweaker.api.item.IIngredient;
import crafttweaker.api.item.IItemStack;
import crafttweaker.api.minecraft.CraftTweakerMC;
import crafttweaker.mc1120.item.MCItemStack;
import crafttweaker.mc1120.recipes.MCRecipeManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.tuple.Pair;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Indexes {@link MCRecipeManager.ActionRemoveRecipesNoIngredients#outputs} by concrete
 * output {@link Item} before iterating {@link MCRecipeManager#recipes}, turning
 * O(Recipes * Outputs) removal scans into O(Recipes + Outputs).
 */
@Mixin(value = MCRecipeManager.ActionRemoveRecipesNoIngredients.class, remap = false)
public abstract class MixinActionRemoveRecipesNoIngredients extends MCRecipeManager.ActionBaseRemoveRecipes {

    @Shadow
    @Final
    private List<Pair<IIngredient, Boolean>> outputs;

    @Inject(method = "apply", at = @At("HEAD"), cancellable = true, remap = false)
    private void gctcore$indexedApply(CallbackInfo ci) {
        ci.cancel();
        List<ResourceLocation> toRemove = new ArrayList<>();
        if (this.outputs == null || this.outputs.isEmpty()) {
            this.removeRecipes(toRemove);
            return;
        }
        IdentityHashMap<Item, List<Pair<IIngredient, Boolean>>> byItem =
                new IdentityHashMap<>(Math.max(16, this.outputs.size()));
        List<Pair<IIngredient, Boolean>> fallback = new ArrayList<>();

        for (int i = 0, n = this.outputs.size(); i < n; i++) {
            Pair<IIngredient, Boolean> pair = this.outputs.get(i);
            IIngredient ing = pair.getKey();
            if (ing == null) {
                continue;
            }
            if (ing.getClass() == MCItemStack.class) {
                Object internal = ing.getInternal();
                if (internal instanceof ItemStack) {
                    ItemStack st = (ItemStack) internal;
                    if (!st.isEmpty()) {
                        byItem.computeIfAbsent(st.getItem(), k -> new ArrayList<>(2)).add(pair);
                        continue;
                    }
                }
            }
            fallback.add(pair);
        }

        boolean hasFallback = !fallback.isEmpty();
        for (Map.Entry<ResourceLocation, IRecipe> entry : MCRecipeManager.recipes) {
            ItemStack recipeOutput = entry.getValue().getRecipeOutput();
            if (recipeOutput == null || recipeOutput.isEmpty()) {
                continue;
            }
            List<Pair<IIngredient, Boolean>> bucket = byItem.get(recipeOutput.getItem());
            if ((bucket == null || bucket.isEmpty()) && !hasFallback) {
                continue;
            }
            IItemStack wrapped = CraftTweakerMC.getIItemStackForMatching(recipeOutput);
            if (wrapped == null) {
                continue;
            }
            if ((bucket != null && gctcore$matchesAny(bucket, wrapped))
                    || (hasFallback && gctcore$matchesAny(fallback, wrapped))) {
                toRemove.add(entry.getKey());
            }
        }
        this.removeRecipes(toRemove);
    }

    @Unique
    private static boolean gctcore$matchesAny(List<Pair<IIngredient, Boolean>> candidates, IItemStack stack) {
        for (int i = 0, n = candidates.size(); i < n; i++) {
            Pair<IIngredient, Boolean> pair = candidates.get(i);
            IIngredient ingredient = pair.getKey();
            if (Boolean.TRUE.equals(pair.getValue())) {
                if (ingredient.matchesExact(stack)) {
                    return true;
                }
            } else if (ingredient.matches(stack)) {
                return true;
            }
        }
        return false;
    }
}
