package com.smd.gctcore.common.mixin.vanilla;

import com.smd.gctcore.common.util.FullGcTrigger;
import net.minecraft.client.Minecraft;
import net.minecraft.world.WorldSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Replaces vanilla's early {@code System.gc()} inside {@link Minecraft#launchIntegratedServer}
 * with a single true STW Full GC once the integrated server has finished starting for the first
 * time in the session, right before opening the local client connection.
 */
@Mixin(Minecraft.class)
public abstract class MixinMinecraftWorldLoadGc {

    @Unique
    private static final AtomicBoolean gctcore$startupFullGcDone = new AtomicBoolean(false);

    @Redirect(
            method = "launchIntegratedServer",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/lang/System;gc()V"
            ),
            require = 0
    )
    private void gctcore$skipEarlyLaunchIntegratedServerGc() {
        // Skip vanilla's early System.gc() before integrated server startup.
    }

    @Inject(
            method = "launchIntegratedServer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/NetworkSystem;addLocalEndpoint()Ljava/net/SocketAddress;"
            )
    )
    private void gctcore$runStartupFullGcBeforeLocalConnect(
            String folderName,
            String worldName,
            @Nullable WorldSettings worldSettingsIn,
            CallbackInfo ci
    ) {
        if (!gctcore$startupFullGcDone.compareAndSet(false, true)) {
            return;
        }
        FullGcTrigger.triggerFullGc();
    }
}
