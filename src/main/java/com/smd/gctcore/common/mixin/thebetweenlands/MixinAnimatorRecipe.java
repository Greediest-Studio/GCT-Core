package com.smd.gctcore.common.mixin.thebetweenlands;

import com.smd.gctcore.common.optimization.BetweenlandsRecipeIndex;
import com.smd.gctcore.common.optimization.VersionedRecipeList;
import net.minecraft.item.ItemStack;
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
import thebetweenlands.api.recipes.IAnimatorRecipe;

import java.util.List;

/**
 * Indexes standard {@code AnimatorRecipe} entries by {@link net.minecraft.item.Item} while keeping
 * dynamic subclasses (e.g. {@code ToolRepairAnimatorRecipe}) in exact priority order via fallback.
 */
@Pseudo
@Mixin(targets = "thebetweenlands.common.recipe.misc.AnimatorRecipe", remap = false)
public abstract class MixinAnimatorRecipe {

    @Shadow
    @Final
    @Mutable
    private static List<IAnimatorRecipe> RECIPES;

    @Shadow
    @Final
    private ItemStack input;

    @Unique
    private static volatile BetweenlandsRecipeIndex<IAnimatorRecipe> gctcore$index;

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void gctcore$trackRecipeChanges(CallbackInfo ci) {
        RECIPES = new VersionedRecipeList<>(RECIPES);
    }

    @Inject(method = "addRecipe(Lthebetweenlands/api/recipes/IAnimatorRecipe;)V", at = @At("RETURN"))
    private static void gctcore$invalidateOnAdd(IAnimatorRecipe recipe, CallbackInfo ci) {
        gctcore$index = null;
    }

    @Inject(method = "removeRecipe(Lthebetweenlands/api/recipes/IAnimatorRecipe;)V", at = @At("RETURN"))
    private static void gctcore$invalidateOnRemove(IAnimatorRecipe recipe, CallbackInfo ci) {
        gctcore$index = null;
    }

    @Inject(method = "getRecipe(Lnet/minecraft/item/ItemStack;)Lthebetweenlands/api/recipes/IAnimatorRecipe;",
            at = @At("HEAD"), cancellable = true)
    private static void gctcore$fastGetRecipe(ItemStack stack, CallbackInfoReturnable<IAnimatorRecipe> cir) {
        if (stack == null || stack.isEmpty()) {
            cir.setReturnValue(null);
            return;
        }
        BetweenlandsRecipeIndex<IAnimatorRecipe> idx = gctcore$index;
        if (idx == null || !idx.matchesList(RECIPES)) {
            idx = BetweenlandsRecipeIndex.buildSingleItem(RECIPES, recipe -> {
                if (recipe != null && "thebetweenlands.common.recipe.misc.AnimatorRecipe".equals(recipe.getClass().getName())) {
                    ItemStack in = ((MixinAnimatorRecipe) (Object) recipe).input;
                    if (in != null && !in.isEmpty()) {
                        return in.getItem();
                    }
                }
                return null;
            });
            gctcore$index = idx;
        }
        cir.setReturnValue(idx.findFirst(stack, r -> r.matchesInput(stack)));
    }
}
