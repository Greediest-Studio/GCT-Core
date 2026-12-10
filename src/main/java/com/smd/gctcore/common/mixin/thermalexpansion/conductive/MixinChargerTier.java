package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import cofh.thermalexpansion.block.machine.TileCharger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = TileCharger.class, remap = false)
abstract class MixinChargerTier {
    @ModifyConstant(method = "getEnergyTransfer", constant = @Constant(intValue = 4), require = 1)
    private int gctcore$transferLimit(int limit) {
        return ConductiveTier.MAX_LEVEL;
    }
}
