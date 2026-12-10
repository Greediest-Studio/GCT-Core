package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import cofh.core.block.TileAugmentableSecure;
import cofh.thermalfoundation.item.ItemUpgrade;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TileAugmentableSecure.class, remap = false)
abstract class MixinTileTier {
    @Shadow(remap = false) public boolean isCreative;
    @Shadow(remap = false) protected byte level;

    @ModifyConstant(method = "setLevel", constant = @Constant(intValue = 4), require = 2)
    private int gctcore$levelLimit(int limit) {
        return ConductiveTier.supports((TileEntity) (Object) this) ? ConductiveTier.MAX_LEVEL : limit;
    }

    @ModifyConstant(method = "getFluidTransfer", constant = @Constant(intValue = 4), require = 1)
    private int gctcore$fluidTransferLimit(int limit) {
        return ConductiveTier.supports((TileEntity) (Object) this) ? ConductiveTier.MAX_LEVEL : limit;
    }

    @ModifyConstant(method = "installUpgrade", constant = @Constant(intValue = 4), require = 1)
    private int gctcore$preserveConductiveOnCreativeUpgrade(int limit) {
        return Math.max(limit, level);
    }

    @Inject(method = "installUpgrade", at = @At("HEAD"), cancellable = true, require = 1)
    private void gctcore$guardUpgrade(ItemStack upgrade, CallbackInfoReturnable<Boolean> cir) {
        if (upgrade.getItem() instanceof ItemUpgrade
                && ConductiveTier.isKit(upgrade.getMetadata())
                && (isCreative || !ConductiveTier.supports((TileEntity) (Object) this))) {
            cir.setReturnValue(false);
        }
    }
}
