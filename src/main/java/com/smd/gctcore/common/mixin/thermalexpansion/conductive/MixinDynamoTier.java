package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import cofh.thermalexpansion.block.dynamo.TileDynamoBase;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = TileDynamoBase.class, remap = false)
abstract class MixinDynamoTier {
    @ModifyConstant(method = {"getNumAugmentSlots", "getBasePower"},
            constant = @Constant(intValue = 4), require = 2)
    private int gctcore$extendDynamoLimit(int limit) {
        return ConductiveTier.MAX_LEVEL;
    }
}
