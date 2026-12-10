package com.smd.gctcore.common.mixin.solarflux;

import com.smd.gctcore.common.optimization.SolarFluxAspectDeferrer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "tk.zeitheron.solarflux.compat.thaumcraft.CompatThaumcraft", remap = false)
public abstract class MixinCompatThaumcraft {

    @Shadow
    public abstract void insertAspect();

    @Inject(method = "insertAspect()V", at = @At("HEAD"), cancellable = true)
    private void gctcore$deferInsertAspect(CallbackInfo ci) {
        if (!SolarFluxAspectDeferrer.isRunningDeferred()) {
            SolarFluxAspectDeferrer.defer(this::insertAspect);
            ci.cancel();
        }
    }
}
