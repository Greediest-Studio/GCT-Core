package com.smd.gctcore.common.mixin.thermaldynamics;

import cofh.thermaldynamics.duct.attachments.servo.ServoFluid;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

@Mixin(value = ServoFluid.class, remap = false)
abstract class MixinServoFluidStats {
    @Inject(method = "<clinit>", at = @At("RETURN"), require = 1)
    private static void gctcore$extendFluidTransfer(CallbackInfo ci) {
        ServoFluid.throttle = Arrays.copyOf(ServoFluid.throttle, ConductiveTier.MAX_LEVEL + 1);
        for (ConductiveTier tier : ConductiveTier.values()) {
            ServoFluid.throttle[tier.level] = 2F + 0.5F * (tier.level - ConductiveTier.RESONANT);
        }
    }
}
