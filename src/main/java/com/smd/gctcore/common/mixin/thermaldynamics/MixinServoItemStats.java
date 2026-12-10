package com.smd.gctcore.common.mixin.thermaldynamics;

import cofh.thermaldynamics.duct.attachments.servo.ServoItem;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

@Mixin(value = ServoItem.class, remap = false)
abstract class MixinServoItemStats {
    @Inject(method = "<clinit>", at = @At("RETURN"), require = 1)
    private static void gctcore$extendItemTransfer(CallbackInfo ci) {
        ServoItem.range = ConductiveTier.extend(ServoItem.range);
        ServoItem.maxSize = ConductiveTier.extend(ServoItem.maxSize);
        ServoItem.tickDelays = ConductiveTier.extend(ServoItem.tickDelays);
        ServoItem.multiStack = Arrays.copyOf(ServoItem.multiStack, ConductiveTier.MAX_LEVEL + 1);
        ServoItem.speedBoost = Arrays.copyOf(ServoItem.speedBoost, ConductiveTier.MAX_LEVEL + 1);
        for (ConductiveTier tier : ConductiveTier.values()) {
            int step = tier.level - ConductiveTier.RESONANT;
            ServoItem.range[tier.level] = ServoItem.range[ConductiveTier.RESONANT];
            ServoItem.maxSize[tier.level] = ServoItem.maxSize[ConductiveTier.RESONANT];
            ServoItem.multiStack[tier.level] = ServoItem.multiStack[ConductiveTier.RESONANT];
            ServoItem.tickDelays[tier.level] = 10 - 2 * step;
            ServoItem.speedBoost[tier.level] = (byte) (3 + step);
        }
    }
}
