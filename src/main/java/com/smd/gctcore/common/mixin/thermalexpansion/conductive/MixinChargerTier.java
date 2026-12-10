package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import cofh.thermalexpansion.block.machine.TileCharger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TileCharger.class, remap = false)
abstract class MixinChargerTier {
    @Shadow(remap = false) @Final @Mutable private static int[] ENERGY_TRANSFER;

    @Inject(method = "<clinit>", at = @At("RETURN"), require = 1)
    private static void gctcore$extendTransfer(CallbackInfo ci) {
        ENERGY_TRANSFER = ConductiveTier.extendCapacities(ENERGY_TRANSFER);
    }

    @ModifyConstant(method = "getEnergyTransfer", constant = @Constant(intValue = 4), require = 1)
    private int gctcore$transferLimit(int limit) {
        return ConductiveTier.MAX_LEVEL;
    }
}
