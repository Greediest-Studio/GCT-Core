package com.smd.gctcore.common.mixin.vanilla;

import mezz.jei.startup.JeiStarter;
import net.minecraft.client.multiplayer.GuiConnecting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Defers opening the multiplayer socket inside GuiConnecting until HEI finishes its
 * background startup, keeping the native connecting screen and cancel button responsive.
 */
@Mixin(GuiConnecting.class)
public abstract class MixinGuiConnectingHeiWait {

    @Shadow
    private boolean cancel;

    @Shadow
    private void connect(String ip, int port) {
        throw new AssertionError();
    }

    @Unique
    private String gctcore$pendingIp;

    @Unique
    private int gctcore$pendingPort;

    @Unique
    private boolean gctcore$waitingForHei;

    @Inject(method = "connect", at = @At("HEAD"), cancellable = true)
    private void gctcore$deferConnectUntilHeiReady(String ip, int port, CallbackInfo ci) {
        if (JeiStarter.isStarting()) {
            this.gctcore$pendingIp = ip;
            this.gctcore$pendingPort = port;
            this.gctcore$waitingForHei = true;
            ci.cancel();
        }
    }

    @Inject(method = "updateScreen", at = @At("HEAD"))
    private void gctcore$startDeferredConnect(CallbackInfo ci) {
        if (!this.gctcore$waitingForHei) {
            return;
        }
        if (this.cancel) {
            this.gctcore$waitingForHei = false;
            this.gctcore$pendingIp = null;
            return;
        }
        if (!JeiStarter.isStarting()) {
            String ip = this.gctcore$pendingIp;
            int port = this.gctcore$pendingPort;
            this.gctcore$waitingForHei = false;
            this.gctcore$pendingIp = null;
            if (ip != null) {
                this.connect(ip, port);
            }
        }
    }
}
