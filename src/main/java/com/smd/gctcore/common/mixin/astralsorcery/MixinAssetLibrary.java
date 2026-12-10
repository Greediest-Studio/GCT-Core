package com.smd.gctcore.common.mixin.astralsorcery;

import com.smd.gctcore.client.PreInitResourceReloadCoalescer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * During PreInit, registering {@code AssetLibrary.resReloadInstance} immediately triggers a full
 * texture preload (~1.0s), which is then invalidated and decoded a second time when PreInit ends
 * and the resource manager runs its coalesced full reload.
 * Skipping the redundant PreInit pass saves ~1.0s while keeping full preloading intact before gameplay.
 */
@Pseudo
@Mixin(targets = "hellfirepvp.astralsorcery.client.util.resource.AssetLibrary", remap = false)
public abstract class MixinAssetLibrary {

    @Inject(method = {"func_110549_a", "onResourceManagerReload"}, at = @At("HEAD"), cancellable = true)
    private void gctcore$skipRedundantPreInitReload(IResourceManager resourceManager, CallbackInfo ci) {
        if (PreInitResourceReloadCoalescer.isPreInitActive()) {
            final IResourceManagerReloadListener self = (IResourceManagerReloadListener) (Object) this;
            PreInitResourceReloadCoalescer.registerFallbackReloadCallback(
                    () -> self.onResourceManagerReload(Minecraft.getMinecraft().getResourceManager()));
            ci.cancel();
        }
    }
}
