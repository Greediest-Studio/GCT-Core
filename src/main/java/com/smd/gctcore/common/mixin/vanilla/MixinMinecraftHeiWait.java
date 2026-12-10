package com.smd.gctcore.common.mixin.vanilla;

import mezz.jei.startup.JeiStarter;
import net.minecraft.client.LoadingScreenRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.world.WorldSettings;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

/**
 * Keeps the vanilla world-loading screen active before IntegratedServer starts if HEI's
 * background startup is still in progress, draining HEI client-thread steps until finished.
 */
@Mixin(Minecraft.class)
public abstract class MixinMinecraftHeiWait {

    @Shadow
    public LoadingScreenRenderer loadingScreen;

    @Shadow
    volatile boolean running;

    @Shadow
    public abstract void shutdown();

    @Inject(
            method = "launchIntegratedServer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/Minecraft;loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;)V",
                    ordinal = 0,
                    shift = At.Shift.AFTER
            ),
            cancellable = true
    )
    private void gctcore$waitForHeiOnWorldLoadingScreen(
            String folderName,
            String worldName,
            @Nullable WorldSettings worldSettingsIn,
            CallbackInfo ci
    ) {
        if (!JeiStarter.isStarting()) {
            return;
        }

        this.loadingScreen.displaySavingString(I18n.format("menu.loadingLevel"));
        while (JeiStarter.isStarting()) {
            if (!this.running) {
                ci.cancel();
                return;
            }
            if (Display.isCloseRequested()) {
                this.shutdown();
                ci.cancel();
                return;
            }
            this.loadingScreen.displayLoadingString("");
            JeiStarter.drain();
            if (JeiStarter.isStarting()) {
                try {
                    Thread.sleep(16L);
                } catch (InterruptedException ignored) {
                }
            }
        }
    }
}
