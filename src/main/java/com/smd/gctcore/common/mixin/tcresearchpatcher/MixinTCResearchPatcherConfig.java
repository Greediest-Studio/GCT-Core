package com.smd.gctcore.common.mixin.tcresearchpatcher;

import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * {@code TCResearchPatcherConfig#onConfigReload} unconditionally calls
 * {@code ConfigManager.sync("tcresearchpatcher", INSTANCE)} without checking {@code event.getModID()},
 * causing 570+ redundant writes when EnderCore probes mods via {@code ConfigFileChangedEvent}.
 */
@Pseudo
@Mixin(targets = "thecodex6824.tcresearchpatcher.TCResearchPatcherConfig", remap = false)
public abstract class MixinTCResearchPatcherConfig {

    @Inject(method = "onConfigReload(Lnet/minecraftforge/fml/client/event/ConfigChangedEvent;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void gctcore$filterModId(ConfigChangedEvent event, CallbackInfo ci) {
        if (event == null || !"tcresearchpatcher".equals(event.getModID())) {
            ci.cancel();
        }
    }
}
