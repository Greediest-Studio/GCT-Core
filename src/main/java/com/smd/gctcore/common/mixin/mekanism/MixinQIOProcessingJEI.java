package com.smd.gctcore.common.mixin.mekanism;

import net.minecraftforge.fml.common.Loader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "mekanism.qioprocessing.client.integration.jei.QIOProcessingJEI", remap = false)
public abstract class MixinQIOProcessingJEI {

    @Inject(method = "register(Lmezz/jei/api/IModRegistry;)V", at = @At("HEAD"), cancellable = true)
    private void gct$skipDisabledPlugin(CallbackInfo ci) {
        // JEI discovers plugins from ASM metadata even when their Forge module is disabled.
        if (!Loader.isModLoaded("mekanismqioprocessing")) {
            ci.cancel();
        }
    }
}
