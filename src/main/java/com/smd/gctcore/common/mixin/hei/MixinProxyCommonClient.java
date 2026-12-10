package com.smd.gctcore.common.mixin.hei;

import com.smd.gctcore.common.config.GCTMixinConfig;
import mezz.jei.startup.ProxyCommonClient;
import net.minecraftforge.client.event.GuiOpenEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Unlocks GuiWorldSelection and GuiMultiplayer while HEI is starting in the background.
 * Waiting is deferred to the native world-loading and server-connecting screens instead.
 */
@Mixin(value = ProxyCommonClient.class, remap = false)
public abstract class MixinProxyCommonClient {

    @Inject(
            method = "onGuiOpen(Lnet/minecraftforge/client/event/GuiOpenEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void gctcore$skipWorldAndServerListGate(GuiOpenEvent event, CallbackInfo ci) {
        if (GCTMixinConfig.enableHEIBackgroundWorldListUnlock) {
            ci.cancel();
        }
    }
}
