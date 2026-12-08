package com.smd.gctcore.common.mixin.ambientsounds;

import com.smd.gctcore.client.AmbientBiomeCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.creativemd.ambientsounds.AmbientEngine", remap = false)
public abstract class MixinAmbientEngine {

    @Inject(method = "init()V", at = @At("HEAD"), remap = false, require = 1)
    private void gctcore$clearBiomeCache(CallbackInfo ci) {
        // 资源包重载与 /ambient-reload 都会重新初始化声音引擎。
        AmbientBiomeCache.clear();
    }
}
