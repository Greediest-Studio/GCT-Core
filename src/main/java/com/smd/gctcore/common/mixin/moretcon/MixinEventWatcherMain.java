package com.smd.gctcore.common.mixin.moretcon;

import com.existingeevee.moretcon.other.EventWatcherMain;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.text.ITextComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = EventWatcherMain.class, remap = false)
public abstract class MixinEventWatcherMain {

    @Redirect(
            method = "sendBeta",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/entity/EntityPlayerSP;sendStatusMessage(Lnet/minecraft/util/text/ITextComponent;Z)V",
                    remap = true),
            require = 1
    )
    private void gctcore$hideIssuesLink(EntityPlayerSP player, ITextComponent message, boolean actionBar) {
        if (!message.getUnformattedText().contains("https://github.com/DabbingEevee/Moar-TCon/issues")) {
            player.sendStatusMessage(message, actionBar);
        }
    }
}
