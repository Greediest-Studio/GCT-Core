package com.smd.gctcore.common.mixin.theimpossiblelibrary;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "mods.thecomputerizer.theimpossiblelibrary.legacy.v12.m2.client.Minecraft1_12_2", remap = false)
public abstract class MixinMinecraft1_12_2 {

    /**
     * The Impossible Library 0.4.7 mistakenly calls Minecraft#isFullScreen() instead of
     * Minecraft#isGamePaused() in Minecraft1_12_2#isPaused(), causing mods such as Music Triggers
     * to treat fullscreen mode as paused and mute background music.
     */
    @Inject(method = "isPaused()Z", at = @At("HEAD"), cancellable = true)
    private void gctcore$fixFullscreenPauseCheck(CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null) {
            cir.setReturnValue(false);
            return;
        }
        GuiScreen screen = mc.currentScreen;
        cir.setReturnValue(mc.isGamePaused() || (mc.world != null && screen != null && screen.doesGuiPauseGame()));
    }
}
