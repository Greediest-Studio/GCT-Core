package com.smd.gctcore.common.mixin.thebetweenlands;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * {@code SteepingPotRecipes.containsInput(ItemStack)} is called for every item tooltip via
 * {@code ItemTooltipHandler.onItemTooltip} (including HEI's background tooltip search index build
 * over tens of thousands of stacks). The original implementation allocates a fresh
 * {@code Ingredient.fromStacks(new ItemStack[]{ (ItemStack) o })} on every slot of every recipe on
 * every call, hammering {@code Ingredient.INSTANCES} ({@code WeakHashMap} under lock) and stalling
 * HEI tooltip indexing for ~20+ seconds.
 *
 * Caching the per-recipe {@code Ingredient[]} once lazily preserves exact {@code Ingredient.apply}
 * semantics with zero per-call {@code Ingredient} allocation.
 */
@Pseudo
@Mixin(targets = "thebetweenlands.common.recipe.misc.SteepingPotRecipes", remap = false)
public abstract class MixinSteepingPotRecipes {

    @Shadow
    private Object[] input;

    @Unique
    private volatile Ingredient[] gctcore$cachedIngredients;

    @Inject(method = "containsInput(Lnet/minecraft/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true)
    private void gctcore$fastContainsInput(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        Ingredient[] cached = this.gctcore$cachedIngredients;
        if (cached == null) {
            Object[] raw = this.input;
            if (raw == null || raw.length == 0) {
                cached = new Ingredient[0];
            } else {
                cached = new Ingredient[raw.length];
                for (int i = 0; i < raw.length; i++) {
                    Object o = raw[i];
                    if (o instanceof ItemStack) {
                        ItemStack inputStack = (ItemStack) o;
                        cached[i] = inputStack.isEmpty()
                                ? Ingredient.EMPTY
                                : Ingredient.fromStacks(inputStack);
                    }
                }
            }
            this.gctcore$cachedIngredients = cached;
        }

        boolean stackEmpty = stack == null || stack.isEmpty();
        for (int i = 0; i < cached.length; i++) {
            Ingredient ingredient = cached[i];
            if (ingredient == null) {
                continue;
            }
            if (!stackEmpty && ingredient == Ingredient.EMPTY) {
                continue;
            }
            if (ingredient.apply(stack)) {
                cir.setReturnValue(true);
                return;
            }
        }
        cir.setReturnValue(false);
    }
}
