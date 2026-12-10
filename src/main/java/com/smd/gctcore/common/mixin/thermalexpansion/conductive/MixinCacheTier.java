package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import cofh.thermalexpansion.block.storage.TileCache;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = TileCache.class, remap = false)
abstract class MixinCacheTier {
    @ModifyConstant(method = "getMaxCapacity", constant = @Constant(intValue = 4), require = 2)
    private static int gctcore$extendCapacityLimit(int limit) {
        return ConductiveTier.MAX_LEVEL;
    }
}
