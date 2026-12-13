package com.smd.gctcore.common.mixin.vanilla.resources;

import com.smd.gctcore.client.DirectoryResourcePackIndex;
import com.smd.gctcore.client.JAOPCAResourceCache;
import com.smd.gctcore.common.config.GCTMixinConfig;
import net.minecraft.client.resources.SimpleReloadableResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SimpleReloadableResourceManager.class)
public abstract class MixinSimpleReloadableResourceManager {

    @Inject(method = "reloadResources", at = @At("HEAD"), require = 1)
    private void gctcore$clearResourceCaches(CallbackInfo ci) {
        if (GCTMixinConfig.enableJAOPCAResourceCache) {
            // 在纹理重载监听器运行前清空，避免切换资源包时沿用旧结果。
            JAOPCAResourceCache.clear();
        }
        if (GCTMixinConfig.enableDirectoryResourcePackOptimization) {
            // 每次资源包重载递增代际，使目录型资源包索引重新扫描最新磁盘状态。
            DirectoryResourcePackIndex.invalidateAll();
        }
    }
}
