package com.smd.gctcore.common.mixin.hammercore;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.zeitheron.hammercore.client.render.Render3D", remap = false)
public abstract class MixinRender3D {
    @Inject(method = "lambda$clientReady$0(Ljava/lang/String;)V", at = @At("HEAD"),
            cancellable = true, require = 1)
    private static void gctcore$hideHammerLibCorruptionNotice(String modId, CallbackInfo ci) {
        if ("hammercore".equals(modId)) {
            ci.cancel();
        }
    }
}
