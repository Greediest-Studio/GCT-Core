package com.smd.gctcore.common.mixin.zenrecipereloading;

import WayofTime.bloodmagic.api.impl.BloodMagicAPI;
import WayofTime.bloodmagic.api.impl.recipe.RecipeBloodAltar;
import com.smd.gctcore.common.integration.zenrecipereloading.BloodMagicReloadTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fixes ZenRecipeReloading's {@code BloodAltarCallbacks$Add#undo()} throwing
 * {@link ArrayIndexOutOfBoundsException} when rolling back recipes whose {@code OreIngredient}
 * references a CrT-registered ore dictionary entry that was already emptied during reload.
 */
@Pseudo
@Mixin(targets = "youyihj.zenrecipereloading.compat.bloodmagic.BloodAltarCallbacks$Add", remap = false)
public abstract class MixinBloodAltarAddCallback {

    @Unique
    private BloodMagicReloadTracker<RecipeBloodAltar> gctcore$tracker;

    public void beforeApply(boolean reload) {
        if (this.gctcore$tracker == null) {
            this.gctcore$tracker = new BloodMagicReloadTracker<RecipeBloodAltar>();
        }
        this.gctcore$tracker.beforeApply(
                ((AccessorBloodMagicRecipeRegistrar) BloodMagicAPI.INSTANCE.getRecipeRegistrar()).gctcore$getAltarRecipes()
        );
    }

    public void afterApply(boolean reload) {
        if (this.gctcore$tracker != null) {
            this.gctcore$tracker.afterApply(
                    ((AccessorBloodMagicRecipeRegistrar) BloodMagicAPI.INSTANCE.getRecipeRegistrar()).gctcore$getAltarRecipes()
            );
        }
    }

    @Inject(method = "undo()V", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void gctcore$undoByTrackedInstance(CallbackInfo ci) {
        if (this.gctcore$tracker != null && this.gctcore$tracker.undo(
                ((AccessorBloodMagicRecipeRegistrar) BloodMagicAPI.INSTANCE.getRecipeRegistrar()).gctcore$getAltarRecipes()
        )) {
            ci.cancel();
        }
    }
}
