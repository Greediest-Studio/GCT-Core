package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import cofh.thermalexpansion.render.item.ModelReservoir;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = ModelReservoir.class, remap = false)
abstract class MixinReservoirBakery {
    @ModifyConstant(method = "bakeItemQuads", constant = @Constant(intValue = 5), require = 1)
    private int gctcore$creativeSpriteIndex(int legacyIndex) {
        return ConductiveTier.MAX_LEVEL + 1;
    }
}
