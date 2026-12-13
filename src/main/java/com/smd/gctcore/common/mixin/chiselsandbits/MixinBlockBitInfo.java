package com.smd.gctcore.common.mixin.chiselsandbits;

import com.smd.gctcore.common.optimization.ChiselsAndBitsReflectionCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "mod.chiselsandbits.chiseledblock.BlockBitInfo", remap = false)
public abstract class MixinBlockBitInfo {

    @Inject(
            method = "getDeclaringClass(Ljava/lang/Class;Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/Class;",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void gctcore$cachedGetDeclaringClass(Class<?> blkClass, String methodName, Class<?>[] args,
                                                        CallbackInfoReturnable<Class<?>> cir) {
        Class<?> resolved = ChiselsAndBitsReflectionCache.resolveDeclaringClassOrFallback(blkClass, methodName, args);
        if (resolved != null) {
            cir.setReturnValue(resolved);
        }
    }
}
