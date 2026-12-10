package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import cofh.thermalexpansion.block.ItemBlockTEBase;
import cofh.thermalexpansion.block.dynamo.ItemBlockDynamo;
import cofh.thermalexpansion.block.machine.ItemBlockMachine;
import cofh.thermalexpansion.block.storage.ItemBlockCache;
import cofh.thermalexpansion.block.storage.ItemBlockCell;
import cofh.thermalexpansion.block.storage.ItemBlockStrongbox;
import cofh.thermalexpansion.block.storage.ItemBlockTank;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemBlockTEBase.class, remap = false)
abstract class MixinItemBlockTier {
    @Inject(method = "getMaxLevel", at = @At("RETURN"), cancellable = true, require = 1)
    private void gctcore$maxConductiveLevel(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        Object item = this;
        if (item instanceof ItemBlockMachine || item instanceof ItemBlockDynamo || item instanceof ItemBlockTank
                || item instanceof ItemBlockCell || item instanceof ItemBlockCache || item instanceof ItemBlockStrongbox) {
            cir.setReturnValue(ConductiveTier.MAX_LEVEL);
        }
    }
}
