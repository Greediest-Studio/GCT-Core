package com.smd.gctcore.common.mixin.crafttweaker;

import crafttweaker.api.item.IItemStack;
import crafttweaker.api.minecraft.CraftTweakerMC;
import crafttweaker.mc1120.recipes.MCRecipeManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collections;

/**
 * Replaces the full O(N) scan of {@link MCRecipeManager#recipes} in
 * {@link MCRecipeManager.ActionRemoveRecipeByRecipeName#apply()} with a direct O(1)
 * {@link ForgeRegistries#RECIPES} lookup when the target name is a canonical {@link ResourceLocation}.
 */
@Mixin(value = MCRecipeManager.ActionRemoveRecipeByRecipeName.class, remap = false)
public abstract class MixinActionRemoveRecipeByRecipeName extends MCRecipeManager.ActionBaseRemoveRecipes {

    @Shadow
    String recipeName;

    @Shadow
    IItemStack filter;

    @Inject(method = "apply", at = @At("HEAD"), cancellable = true, remap = false)
    private void gctcore$directLookupApply(CallbackInfo ci) {
        String name = this.recipeName;
        if (name == null) {
            ci.cancel();
            this.removeRecipes(Collections.emptyList());
            return;
        }
        int colon = name.indexOf(':');
        if (colon <= 0) {
            return;
        }
        ResourceLocation key = new ResourceLocation(name);
        if (!name.equals(key.toString())) {
            return;
        }
        ci.cancel();
        IRecipe recipe = ForgeRegistries.RECIPES.getValue(key);
        if (recipe == null) {
            this.removeRecipes(Collections.emptyList());
            return;
        }
        if (this.filter != null) {
            IItemStack out = CraftTweakerMC.getIItemStackForMatching(recipe.getRecipeOutput());
            if (out == null || !this.filter.matches(out)) {
                this.removeRecipes(Collections.emptyList());
                return;
            }
        }
        this.removeRecipes(Collections.singletonList(key));
    }
}
