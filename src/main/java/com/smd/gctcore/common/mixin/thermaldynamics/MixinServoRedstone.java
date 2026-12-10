package com.smd.gctcore.common.mixin.thermaldynamics;

import cofh.thermaldynamics.duct.attachments.servo.ServoBase;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

@Mixin(value = ServoBase.class, remap = false)
abstract class MixinServoRedstone {
    @Shadow(remap = false) @Final @Mutable public static String[] NAMES;
    @Shadow(remap = false) static boolean[] redstoneControl;

    @Inject(method = "<clinit>", at = @At("RETURN"), require = 1)
    private static void gctcore$extendRedstoneSettings(CallbackInfo ci) {
        NAMES = Arrays.copyOf(NAMES, ConductiveTier.MAX_LEVEL + 1);
        NAMES[5] = "conductive";
        NAMES[6] = "crystalline";
        NAMES[7] = "thermal_entropy";
        redstoneControl = Arrays.copyOf(redstoneControl, NAMES.length);
        Arrays.fill(redstoneControl, ConductiveTier.FIRST_LEVEL, NAMES.length, true);
    }
}
