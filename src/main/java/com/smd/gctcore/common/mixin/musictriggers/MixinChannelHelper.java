package com.smd.gctcore.common.mixin.musictriggers;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Pseudo
@Mixin(targets = "mods.thecomputerizer.musictriggers.api.data.channel.ChannelHelper", remap = false)
public abstract class MixinChannelHelper {
    @Shadow @Final private Map<String, ?> channels;

    @Inject(method = "canVanillaMusicPlay()Z", at = @At("HEAD"), cancellable = true)
    private void gctcore$allowVanillaMusicWithoutCustomChannels(CallbackInfoReturnable<Boolean> cir) {
        // Music Triggers 7.0.4 can block vanilla music even with only its built-in channels.
        synchronized (this.channels) {
            for (String name : this.channels.keySet()) {
                if (!"jukebox".equals(name) && !"preview".equals(name)) return;
            }
        }
        cir.setReturnValue(true);
    }
}
