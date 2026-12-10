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
import thebetweenlands.api.recipes.IPestleAndMortarRecipe;

import java.util.List;

/**
 * Indexes {@code PestleAndMortarRecipe.recipes} by {@link net.minecraft.item.Item} for O(1) lookup
 * in {@code getResult} / {@code getRecipe}, and avoids calling {@code this.input.copy()} inside
 * {@code matches(ItemStack)}.
 */
@Pseudo
@Mixin(targets = "thebetweenlands.common.recipe.mortar.PestleAndMortarRecipe", remap = false)
public abstract class MixinPestleAndMortarRecipe {

    @Shadow
    @Final
    @Mutable
    private static List<IPestleAndMortarRecipe> recipes;

    @Shadow
    @Final
    private ItemStack input;

    @Shadow
    public static boolean doesInputMatch(ItemStack input, ItemStack stack, boolean matchCount) {
        return false;
    }

    @Unique
    private static volatile BetweenlandsRecipeIndex<IPestleAndMortarRecipe> gctcore$index;

    @Unique
    private static volatile boolean gctcore$hookRegistered;

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void gctcore$trackRecipeChanges(CallbackInfo ci) {
        recipes = new VersionedRecipeList<>(recipes);
    }

    @Inject(method = "addRecipe(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;)V", at = @At("RETURN"))
    private static void gctcore$invalidateOnAddStacks(ItemStack output, ItemStack input, CallbackInfo ci) {
        gctcore$index = null;
    }

    @Inject(method = "addRecipe(Lthebetweenlands/api/recipes/IPestleAndMortarRecipe;)V", at = @At("RETURN"))
    private static void gctcore$invalidateOnAddObj(IPestleAndMortarRecipe recipe, CallbackInfo ci) {
        gctcore$index = null;
    }

    @Inject(method = "removeRecipe(Lthebetweenlands/api/recipes/IPestleAndMortarRecipe;)V", at = @At("RETURN"))
    private static void gctcore$invalidateOnRemove(IPestleAndMortarRecipe recipe, CallbackInfo ci) {
        gctcore$index = null;
    }

    @Inject(method = "matches(Lnet/minecraft/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true)
    private void gctcore$fastMatches(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(stack != null && doesInputMatch(this.input, stack, false));
    }

    @Inject(method = "getResult(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;Z)Lnet/minecraft/item/ItemStack;",
            at = @At("HEAD"), cancellable = true)
    private static void gctcore$fastGetResult(ItemStack input, ItemStack output, boolean inputOnly, CallbackInfoReturnable<ItemStack> cir) {
        BetweenlandsRecipeIndex<IPestleAndMortarRecipe> idx = gctcore$ensureIndex();
        IPestleAndMortarRecipe found = idx.findFirst(input, r -> r.matchesInput(input, output, inputOnly));
        cir.setReturnValue(found != null ? found.getOutput(input, output) : ItemStack.EMPTY);
    }

    @Inject(method = "getRecipe(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;Z)Lthebetweenlands/api/recipes/IPestleAndMortarRecipe;",
            at = @At("HEAD"), cancellable = true)
    private static void gctcore$fastGetRecipe(ItemStack input, ItemStack output, boolean inputOnly, CallbackInfoReturnable<IPestleAndMortarRecipe> cir) {
        BetweenlandsRecipeIndex<IPestleAndMortarRecipe> idx = gctcore$ensureIndex();
        cir.setReturnValue(idx.findFirst(input, r -> r.matchesInput(input, output, inputOnly)));
    }

    @Unique
    private static BetweenlandsRecipeIndex<IPestleAndMortarRecipe> gctcore$ensureIndex() {
        if (!gctcore$hookRegistered) {
            gctcore$hookRegistered = true;
            BetweenlandsRecipeIndex.setPestleMightMatchHook(stack -> gctcore$ensureIndex().mightMatch(stack));
        }
        BetweenlandsRecipeIndex<IPestleAndMortarRecipe> idx = gctcore$index;
        if (idx == null || !idx.matchesList(recipes)) {
            idx = BetweenlandsRecipeIndex.buildSingleItem(recipes, recipe -> {
                if (recipe != null && "thebetweenlands.common.recipe.mortar.PestleAndMortarRecipe".equals(recipe.getClass().getName())) {
                    ItemStack in = ((MixinPestleAndMortarRecipe) (Object) recipe).input;
                    if (in != null && !in.isEmpty()) {
                        return in.getItem();
                    }
                }
                return null;
            });
            gctcore$index = idx;
        }
        return idx;
    }
}
