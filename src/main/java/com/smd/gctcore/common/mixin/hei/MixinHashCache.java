package com.smd.gctcore.common.mixin.hei;

import com.smd.gctcore.common.integration.jei.HeiHashCacheHelper;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 新 HEI 将物品和流体的哈希缓存统一封装为 HashCache。 */
@Pseudo
@Mixin(targets = "mezz.jei.util.HashCache", remap = false)
public abstract class MixinHashCache {

    @Inject(method = "<init>()V", at = @At("RETURN"), require = 1, remap = false)
    private void gctcore$registerHashCache(CallbackInfo ci) {
        HeiHashCacheHelper.registerHashCache((Object2IntOpenHashMap<?>) (Object) this);
    }

    @Inject(method = "put(Ljava/lang/Object;I)I", at = @At("HEAD"), cancellable = true,
            require = 1, remap = false)
    private void gctcore$skipPostLoadCachePut(Object key, int value, CallbackInfoReturnable<Integer> cir) {
        if (!HeiHashCacheHelper.isCachingActive()) {
            cir.setReturnValue(0);
        }
    }
}
