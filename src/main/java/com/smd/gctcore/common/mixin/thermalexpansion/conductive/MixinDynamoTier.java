package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import cofh.thermalexpansion.block.dynamo.TileDynamoBase;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

@Mixin(value = TileDynamoBase.class, remap = false)
abstract class MixinDynamoTier {
    @Shadow(remap = false) protected static int[] POWER_SCALING;
    @Shadow(remap = false) public static byte[] numAugments;

    @Inject(method = "config", at = @At("RETURN"), require = 1)
    private static void gctcore$extendDynamoScaling(CallbackInfo ci) {
        POWER_SCALING = ConductiveTier.extend(POWER_SCALING);
        numAugments = Arrays.copyOf(numAugments, ConductiveTier.MAX_LEVEL + 1);
        for (ConductiveTier tier : ConductiveTier.values()) {
            POWER_SCALING[tier.level] = POWER_SCALING[ConductiveTier.RESONANT]
                    + 50 * (tier.level - ConductiveTier.RESONANT);
            numAugments[tier.level] = tier.augmentSlots;
        }
    }

    @ModifyConstant(method = {"getNumAugmentSlots", "getBasePower"},
            constant = @Constant(intValue = 4), require = 2)
    private int gctcore$extendDynamoLimit(int limit) {
        return ConductiveTier.MAX_LEVEL;
    }
}
