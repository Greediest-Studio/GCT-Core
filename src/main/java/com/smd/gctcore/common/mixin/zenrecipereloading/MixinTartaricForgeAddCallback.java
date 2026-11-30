package com.smd.gctcore.common.mixin.zenrecipereloading;

import WayofTime.bloodmagic.api.impl.BloodMagicAPI;
import WayofTime.bloodmagic.api.impl.recipe.RecipeTartaricForge;
import com.smd.gctcore.common.integration.zenrecipereloading.BloodMagicReloadTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fixes ZenRecipeReloading's {@code TartaricForgeCallbacks$Add#undo()} throwing
 * {@link IndexOutOfBoundsException} when rolling back recipes referencing CrT-registered
 * ore dictionary entries that were already emptied earlier in the FIFO rollback queue.
 */
@Pseudo
@Mixin(targets = "youyihj.zenrecipereloading.compat.bloodmagic.TartaricForgeCallbacks$Add", remap = false)
public abstract class MixinTartaricForgeAddCallback {

    @Unique
    private BloodMagicReloadTracker<RecipeTartaricForge> gctcore$tracker;

    public void beforeApply(boolean reload) {
        if (this.gctcore$tracker == null) {
            this.gctcore$tracker = new BloodMagicReloadTracker<RecipeTartaricForge>();
        }
        this.gctcore$tracker.beforeApply(
                ((AccessorBloodMagicRecipeRegistrar) BloodMagicAPI.INSTANCE.getRecipeRegistrar()).gctcore$getTartaricForgeRecipes()
        );
    }

    public void afterApply(boolean reload) {
        if (this.gctcore$tracker != null) {
            this.gctcore$tracker.afterApply(
                    ((AccessorBloodMagicRecipeRegistrar) BloodMagicAPI.INSTANCE.getRecipeRegistrar()).gctcore$getTartaricForgeRecipes()
            );
        }
    }

    @Inject(method = "undo()V", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void gctcore$undoByTrackedInstance(CallbackInfo ci) {
        if (this.gctcore$tracker != null && this.gctcore$tracker.undo(
                ((AccessorBloodMagicRecipeRegistrar) BloodMagicAPI.INSTANCE.getRecipeRegistrar()).gctcore$getTartaricForgeRecipes()
        )) {
            ci.cancel();
        }
    }
}
