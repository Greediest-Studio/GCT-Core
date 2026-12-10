package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import cofh.thermalexpansion.block.storage.TileTank;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = TileTank.class, remap = false)
abstract class MixinTankTier {
    @ModifyConstant(method = "getMaxCapacity", constant = @Constant(intValue = 4), require = 2)
    private static int gctcore$capacityLimit(int limit) {
        return ConductiveTier.MAX_LEVEL;
    }
}
