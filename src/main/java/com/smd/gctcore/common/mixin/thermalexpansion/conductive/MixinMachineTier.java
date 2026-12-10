package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

@Mixin(targets = "cofh.thermalexpansion.block.machine.TileMachineBase", remap = false)
abstract class MixinMachineTier {
    @Shadow(remap = false) public static int[] POWER_SCALING;
    @Shadow(remap = false) public static int[] ENERGY_SCALING;
    @Shadow(remap = false) public static byte[] NUM_AUGMENTS;

    @Inject(method = "config", at = @At("RETURN"), require = 1)
    private static void gctcore$extendScaling(CallbackInfo ci) {
        POWER_SCALING = ConductiveTier.extend(POWER_SCALING);
        ENERGY_SCALING = ConductiveTier.extend(ENERGY_SCALING);
        NUM_AUGMENTS = Arrays.copyOf(NUM_AUGMENTS, ConductiveTier.MAX_LEVEL + 1);
        for (ConductiveTier tier : ConductiveTier.values()) {
            POWER_SCALING[tier.level] = POWER_SCALING[ConductiveTier.RESONANT]
                    + 50 * (tier.level - ConductiveTier.RESONANT);
            ENERGY_SCALING[tier.level] = ENERGY_SCALING[ConductiveTier.RESONANT];
            NUM_AUGMENTS[tier.level] = tier.augmentSlots;
        }
    }

    @ModifyConstant(method = {"getNumAugmentSlots", "getBasePower", "getBaseEnergy"},
            constant = @Constant(intValue = 4), require = 3)
    private int gctcore$extendScalingLimit(int limit) {
        return ConductiveTier.MAX_LEVEL;
    }
}
