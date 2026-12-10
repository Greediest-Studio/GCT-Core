package com.smd.gctcore.common.mixin.thermaldynamics;

import cofh.thermaldynamics.duct.attachments.ConnectionBase;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = ConnectionBase.class, remap = false)
abstract class MixinConnectionTier {
    @ModifyConstant(method = "readFromNBT", constant = @Constant(intValue = 5), require = 1)
    private int gctcore$savedTierCount(int original) {
        return ConductiveTier.MAX_LEVEL + 1;
    }
}
