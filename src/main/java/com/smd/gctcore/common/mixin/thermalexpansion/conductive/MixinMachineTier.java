package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import cofh.thermalexpansion.block.machine.TileMachineBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = TileMachineBase.class, remap = false)
abstract class MixinMachineTier {
    @ModifyConstant(method = {"getNumAugmentSlots", "getBasePower", "getBaseEnergy"},
            constant = @Constant(intValue = 4), require = 3)
    private int gctcore$extendScalingLimit(int limit) {
        return ConductiveTier.MAX_LEVEL;
    }
}
