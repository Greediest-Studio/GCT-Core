package com.smd.gctcore.common.mixin.thebetweenlands;

import com.smd.gctcore.common.optimization.BetweenlandsRecipeIndex;
import com.smd.gctcore.common.optimization.VersionedRecipeList;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * {@code SteepingPotRecipes.containsInput(ItemStack)} is called for every item tooltip via
 * {@code ItemTooltipHandler.onItemTooltip} (including HEI's background tooltip search index build
 * over tens of thousands of stacks).
 * <ol>
 *   <li>Caches the per-recipe {@code Ingredient[]} lazily to avoid per-call {@code Ingredient} allocation.</li>
 *   <li>Indexes {@code SteepingPotRecipes.recipes} by {@link Item} for O(1) lookup in
 *       {@code getRecipeForInputStack(ItemStack)} for all non-empty stacks.</li>
 * </ol>
 */
@Pseudo
@Mixin(targets = "thebetweenlands.common.recipe.misc.SteepingPotRecipes", remap = false)
public abstract class MixinSteepingPotRecipes {

    @Shadow
    @Final
    @Mutable
    private static List<Object> recipes;

    @Shadow
    private Object[] input;

    @Shadow
    public abstract boolean containsInput(ItemStack stack);

    @Unique
    private volatile Ingredient[] gctcore$cachedIngredients;

    @Unique
    private static volatile BetweenlandsRecipeIndex<Object> gctcore$inputIndex;

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void gctcore$trackRecipeChanges(CallbackInfo ci) {
        recipes = new VersionedRecipeList<>(recipes);
    }

    @Inject(method = "getRecipeForInputStack(Lnet/minecraft/item/ItemStack;)Lthebetweenlands/common/recipe/misc/SteepingPotRecipes;",
            at = @At("HEAD"), cancellable = true)
    private static void gctcore$fastGetRecipeForInputStack(ItemStack stack, CallbackInfoReturnable<Object> cir) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        BetweenlandsRecipeIndex<Object> idx = gctcore$inputIndex;
        if (idx == null || !idx.matchesList(recipes)) {
            idx = BetweenlandsRecipeIndex.buildMultiItem(recipes, recipe -> {
                if (recipe == null || !"thebetweenlands.common.recipe.misc.SteepingPotRecipes".equals(recipe.getClass().getName())) {
                    return null;
                }
                Object[] raw = ((MixinSteepingPotRecipes) recipe).input;
                if (raw == null || raw.length == 0) {
                    return Collections.emptyList();
                }
                List<Item> items = null;
                for (int i = 0; i < raw.length; i++) {
                    Object o = raw[i];
                    if (o instanceof ItemStack) {
                        ItemStack is = (ItemStack) o;
                        if (!is.isEmpty()) {
                            if (items == null) {
                                items = new ArrayList<>(4);
                            }
                            items.add(is.getItem());
                        }
                    }
                }
                return items != null ? items : Collections.emptyList();
            });
            gctcore$inputIndex = idx;
        }
        cir.setReturnValue(idx.findFirst(stack, r -> ((MixinSteepingPotRecipes) r).containsInput(stack)));
    }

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
