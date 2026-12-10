package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "cofh.thermalexpansion.block.storage.TileCell", remap = false)
abstract class MixinCellTier {
    @Shadow(remap = false) @Final @Mutable public static int[] CAPACITY;
    @Shadow(remap = false) @Final @Mutable public static int[] RECV;
    @Shadow(remap = false) @Final @Mutable public static int[] SEND;
    @Shadow(remap = false) @Final @Mutable public static int[] XFER_SCALE;

    @Inject(method = "<clinit>", at = @At("RETURN"), require = 1)
    private static void gctcore$extendTransferScale(CallbackInfo ci) {
        XFER_SCALE = ConductiveTier.extendCapacities(XFER_SCALE);
    }

    @Inject(method = "config", at = @At("RETURN"), require = 1)
    private static void gctcore$extendCapacity(CallbackInfo ci) {
        CAPACITY = ConductiveTier.extendCapacities(CAPACITY);
        RECV = ConductiveTier.extendCapacities(RECV);
        SEND = ConductiveTier.extendCapacities(SEND);
    }

    @ModifyConstant(method = "getMaxCapacity", constant = @Constant(intValue = 4), require = 2)
    private static int gctcore$capacityLimit(int limit) {
        return ConductiveTier.MAX_LEVEL;
    }
}
