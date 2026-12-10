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
import thebetweenlands.api.recipes.IPurifierRecipe;
import thebetweenlands.common.recipe.purifier.PurifierRecipeStandard;

import java.util.List;

/**
 * Indexes standard {@code PurifierRecipeStandard} entries by {@link net.minecraft.item.Item} while
 * keeping dynamic recipes (corrodible tools, aspect vials, custom) in exact priority order.
 */
@Pseudo
@Mixin(targets = "thebetweenlands.common.recipe.purifier.PurifierRecipe", remap = false)
public abstract class MixinPurifierRecipe {

    @Shadow
    @Final
    @Mutable
    private static List<IPurifierRecipe> RECIPES;

    @Unique
    private static volatile BetweenlandsRecipeIndex<IPurifierRecipe> gctcore$index;

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void gctcore$trackRecipeChanges(CallbackInfo ci) {
        RECIPES = new VersionedRecipeList<>(RECIPES);
    }

    @Inject(method = "addRecipe(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;)V", at = @At("RETURN"))
    private static void gctcore$invalidateOnAddStacks(ItemStack output, ItemStack input, CallbackInfo ci) {
        gctcore$index = null;
    }

    @Inject(method = "addRecipe(Lthebetweenlands/api/recipes/IPurifierRecipe;)V", at = @At("RETURN"))
    private static void gctcore$invalidateOnAddObj(IPurifierRecipe recipe, CallbackInfo ci) {
        gctcore$index = null;
    }

    @Inject(method = "removeRecipe(Lthebetweenlands/api/recipes/IPurifierRecipe;)V", at = @At("RETURN"))
    private static void gctcore$invalidateOnRemove(IPurifierRecipe recipe, CallbackInfo ci) {
        gctcore$index = null;
    }

    @Inject(method = "getRecipeOutput(Lnet/minecraft/item/ItemStack;)Lnet/minecraft/item/ItemStack;",
            at = @At("HEAD"), cancellable = true)
    private static void gctcore$fastGetRecipeOutput(ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        BetweenlandsRecipeIndex<IPurifierRecipe> idx = gctcore$index;
        if (idx == null || !idx.matchesList(RECIPES)) {
            idx = BetweenlandsRecipeIndex.buildSingleItem(RECIPES, recipe -> {
                if (recipe != null && recipe.getClass() == PurifierRecipeStandard.class) {
                    ItemStack in = ((PurifierRecipeStandard) recipe).getInput();
                    if (in != null && !in.isEmpty()) {
                        return in.getItem();
                    }
                }
                return null;
            });
            gctcore$index = idx;
        }
        IPurifierRecipe found = idx.findFirst(stack, r -> r.matchesInput(stack));
        cir.setReturnValue(found != null ? found.getOutput(stack) : ItemStack.EMPTY);
    }
}
