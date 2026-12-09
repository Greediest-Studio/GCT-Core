package com.smd.gctcore.common.mixin.hooked;

import com.smd.gctcore.common.integration.hooked.VoidHookIntegration;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import thecodewarrior.hooked.common.HookType;
import thecodewarrior.hooked.common.capability.EnumHookStatus;
import thecodewarrior.hooked.common.capability.HookInfo;
import thecodewarrior.hooked.common.capability.HooksCap;

@Pseudo
@Mixin(targets = "thecodewarrior.hooked.common.network.PacketFireHook", remap = false)
public abstract class MixinPacketFireHook {
    @Inject(method = "doTheThing", at = @At("HEAD"))
    private void gctcore$ensureVoidHookType(EntityPlayer player, CallbackInfo ci) {
        if (!VoidHookIntegration.isVoidHookActive(player)) return;
        HooksCap cap = player.getCapability(HooksCap.Companion.getCAPABILITY(), null);
        if (cap == null) return;

        cap.setHookType(HookType.ENDER);
        boolean repositioning = false;
        for (HookInfo hook : cap.getHooks()) {
            if (hook.getStatus() == EnumHookStatus.PLANTED && hook.getBlock() == null) {
                hook.setStatus(EnumHookStatus.TORETRACT);
                repositioning = true;
            }
        }
        if (repositioning) cap.updatePos();
    }
}
