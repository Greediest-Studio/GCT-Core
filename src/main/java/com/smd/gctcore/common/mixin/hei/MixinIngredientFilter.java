package com.smd.gctcore.common.mixin.hei;

import com.smd.gctcore.common.config.GCTMixinConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Directly returns {@code size()} from HEI's {@code IngredientFilter.collapsedSize()},
 * skipping the per-frame full-list loop when collapsible groups are disabled.
 */
@Pseudo
@Mixin(targets = "mezz.jei.ingredients.IngredientFilter", remap = false)
public abstract class MixinIngredientFilter {

    @Shadow(remap = false)
    public abstract int size();

    @Inject(method = "collapsedSize()I", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void gctcore$skipCollapsedSizeCount(CallbackInfoReturnable<Integer> cir) {
        if (GCTMixinConfig.enableHEICollapsedSizeCache) {
            cir.setReturnValue(this.size());
        }
    }
}
