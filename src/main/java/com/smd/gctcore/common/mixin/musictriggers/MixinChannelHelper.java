package com.smd.gctcore.common.mixin.musictriggers;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

@Pseudo
@Mixin(targets = "mods.thecomputerizer.musictriggers.api.data.channel.ChannelHelper", remap = false)
public abstract class MixinChannelHelper {
    @Shadow @Final private Map<String, ?> channels;

    @Shadow public abstract boolean checkForJukebox();

    @Unique private volatile boolean gctcore$jukeboxPlaying;
    @Unique private final AtomicBoolean gctcore$jukeboxCheckQueued = new AtomicBoolean();

    @Inject(method = "checkForJukebox()Z", at = @At("HEAD"), cancellable = true)
    private void gctcore$checkJukeboxOnClientThread(CallbackInfoReturnable<Boolean> cir) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.isCallingFromMinecraftThread()) return;

        // Music Triggers' custom tick runs off-thread; world access must stay on the client thread.
        // Reuse the original check there and let the music thread read the last completed result.
        if (this.gctcore$jukeboxCheckQueued.compareAndSet(false, true)) {
            minecraft.addScheduledTask(() -> {
                try {
                    this.gctcore$jukeboxPlaying = this.checkForJukebox();
                } finally {
                    this.gctcore$jukeboxCheckQueued.set(false);
                }
            });
        }
        cir.setReturnValue(this.gctcore$jukeboxPlaying);
    }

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
