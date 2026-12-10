package com.smd.gctcore.common.mixin.thebetweenlands;

import com.smd.gctcore.common.optimization.BetweenlandsRecipeIndex;
import com.smd.gctcore.common.optimization.VersionedRecipeList;
import net.minecraft.item.Item;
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
import thebetweenlands.api.recipes.ICompostBinRecipe;

import java.util.List;

/**
 * Indexes {@code CompostRecipe.RECIPES} by {@link Item} for O(1) lookup in
 * {@code CompostRecipe.getCompostRecipe(ItemStack)}, preserving exact order for any custom
 * {@code ICompostBinRecipe} implementations.
 */
@Pseudo
@Mixin(targets = "thebetweenlands.common.recipe.misc.CompostRecipe", remap = false)
public abstract class MixinCompostRecipe {

    @Shadow
    @Final
    @Mutable
    public static List<ICompostBinRecipe> RECIPES;

    @Shadow
    private ItemStack input;

    @Unique
    private static volatile BetweenlandsRecipeIndex<ICompostBinRecipe> gctcore$index;

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void gctcore$trackRecipeChanges(CallbackInfo ci) {
        RECIPES = new VersionedRecipeList<>(RECIPES);
    }

    @Inject(method = "addRecipe(Lthebetweenlands/api/recipes/ICompostBinRecipe;)V", at = @At("RETURN"))
    private static void gctcore$invalidateOnAddObj(ICompostBinRecipe recipe, CallbackInfo ci) {
        gctcore$index = null;
    }

    @Inject(method = "addRecipe(IILnet/minecraft/item/ItemStack;)V", at = @At("RETURN"))
    private static void gctcore$invalidateOnAddStack(int time, int amount, ItemStack stack, CallbackInfo ci) {
        gctcore$index = null;
    }

    @Inject(method = "addRecipe(IILnet/minecraft/item/Item;)V", at = @At("RETURN"))
    private static void gctcore$invalidateOnAddItem(int time, int amount, Item item, CallbackInfo ci) {
        gctcore$index = null;
    }

    @Inject(method = "removeRecipe(Lthebetweenlands/api/recipes/ICompostBinRecipe;)V", at = @At("RETURN"))
    private static void gctcore$invalidateOnRemove(ICompostBinRecipe recipe, CallbackInfo ci) {
        gctcore$index = null;
    }

    @Inject(method = "getCompostRecipe(Lnet/minecraft/item/ItemStack;)Lthebetweenlands/api/recipes/ICompostBinRecipe;",
            at = @At("HEAD"), cancellable = true)
    private static void gctcore$fastGetCompostRecipe(ItemStack stack, CallbackInfoReturnable<ICompostBinRecipe> cir) {
        BetweenlandsRecipeIndex<ICompostBinRecipe> idx = gctcore$index;
        if (idx == null || !idx.matchesList(RECIPES)) {
            idx = BetweenlandsRecipeIndex.buildSingleItem(RECIPES, recipe -> {
                if (recipe != null && "thebetweenlands.common.recipe.misc.CompostRecipe".equals(recipe.getClass().getName())) {
                    ItemStack in = ((MixinCompostRecipe) (Object) recipe).input;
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
