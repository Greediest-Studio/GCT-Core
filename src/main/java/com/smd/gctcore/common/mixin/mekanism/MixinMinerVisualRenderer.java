package com.smd.gctcore.common.mixin.mekanism;

import com.smd.gctcore.common.integration.mekanism.MekanismRangeHelper;
import mekanism.client.render.MinerVisualRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Raises the Digital Miner visualization box radius limit to match upgraded max radius.
 */
@Mixin(value = MinerVisualRenderer.class, remap = false)
public abstract class MixinMinerVisualRenderer {

    @ModifyConstant(method = "getList", constant = @Constant(intValue = 64))
    private static int gct$expandVisualRenderCap(int original) {
        return MekanismRangeHelper.getMaxPossibleVisualRadius();
    }
}
