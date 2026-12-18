package com.smd.gctcore.common.mixin.zenutils;

import com.smd.gctcore.common.optimization.ZenUtilsLogFlushRegistry;
import crafttweaker.runtime.ScriptLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Flushes buffered {@code ZenUtilsFileLogger} instances as soon as each script loading pass completes.
 */
@Pseudo
@Mixin(targets = "youyihj.zenutils.impl.runtime.ZenUtilsTweaker", remap = false)
public abstract class MixinZenUtilsTweakerFlush {

    @Inject(method = "loadScriptInternal(ZLcrafttweaker/runtime/ScriptLoader;)Z", at = @At("RETURN"), require = 0)
    private void gctcore$flushAfterLoaderPass(boolean isSyntaxCommand, ScriptLoader loader, CallbackInfoReturnable<Boolean> cir) {
        ZenUtilsLogFlushRegistry.flushAll();
    }

    @Inject(method = "loadScriptInternal(ZLjava/lang/String;)Z", at = @At("RETURN"), require = 0)
    private void gctcore$flushAfterNamedLoaderPass(boolean isSyntaxCommand, String loaderName, CallbackInfoReturnable<Boolean> cir) {
        ZenUtilsLogFlushRegistry.flushAll();
    }
}
