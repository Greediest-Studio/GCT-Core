package com.smd.gctcore.common.mixin.hooked;

import com.smd.gctcore.common.integration.hooked.VoidHookIntegration;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "thecodewarrior.hooked.client.HookRenderHandler", remap = false)
public abstract class MixinHookRenderHandler {
    @Inject(method = "render", at = @At("HEAD"))
    private void gctcore$beginVoidHookRender(Entity entity, CallbackInfo ci) {
        if (entity instanceof EntityPlayer) VoidHookIntegration.beginRender((EntityPlayer) entity);
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void gctcore$endVoidHookRender(Entity entity, CallbackInfo ci) {
        VoidHookIntegration.endRender();
    }
}
