package com.smd.gctcore.common.mixin.tconstruct;

import com.google.common.collect.ImmutableSet;
import com.smd.gctcore.common.config.GCTMixinConfig;
import com.smd.gctcore.common.optimization.TinkerToolPartCache;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.TinkerRegistry;
import slimeknights.tconstruct.library.tools.ToolCore;

import java.util.Set;

/**
 * 缓存 {@link TinkerRegistry#getTools()} 返回的 {@link ImmutableSet}，
 * 避免每次调用都对全部注册工具执行 {@code ImmutableSet.copyOf(tools)}。
 */
@Mixin(value = TinkerRegistry.class, remap = false)
public abstract class MixinTinkerRegistry {

    @Shadow
    @Final
    private static Set<ToolCore> tools;

    @Unique
    private static volatile ImmutableSet<ToolCore> gctcore$cachedTools;

    @Unique
    private static volatile int gctcore$cachedToolsSize = -1;

    @Inject(method = "registerTool", at = @At("TAIL"))
    private static void gctcore$invalidateToolsCacheOnRegister(ToolCore tool, CallbackInfo ci) {
        gctcore$cachedTools = null;
        gctcore$cachedToolsSize = -1;
        TinkerToolPartCache.invalidate();
    }

    @Inject(method = "getTools", at = @At("HEAD"), cancellable = true)
    private static void gctcore$getCachedTools(CallbackInfoReturnable<Set<ToolCore>> cir) {
        if (!GCTMixinConfig.enableTinkerToolCache) {
            return;
        }
        int currentSize = tools.size();
        ImmutableSet<ToolCore> cached = gctcore$cachedTools;
        if (cached != null && gctcore$cachedToolsSize == currentSize) {
            cir.setReturnValue(cached);
            return;
        }
        ImmutableSet<ToolCore> fresh = ImmutableSet.copyOf(tools);
        gctcore$cachedTools = fresh;
        gctcore$cachedToolsSize = fresh.size();
        TinkerToolPartCache.syncSize(fresh.size());
        cir.setReturnValue(fresh);
    }
}
