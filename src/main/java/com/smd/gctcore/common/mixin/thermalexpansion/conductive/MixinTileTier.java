package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import cofh.thermalfoundation.item.ItemUpgrade;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "cofh.core.block.TileAugmentableSecure", remap = false)
abstract class MixinTileTier {
    @Shadow(remap = false) @Final @Mutable private static int[] FLUID_TRANSFER;
    @Shadow(remap = false) @Final @Mutable private static int[] ITEM_TRANSFER;
    @Shadow(remap = false) public boolean isCreative;
    @Shadow(remap = false) protected byte level;

    @Inject(method = "<clinit>", at = @At("RETURN"), require = 1)
    private static void gctcore$extendTransfers(CallbackInfo ci) {
        FLUID_TRANSFER = ConductiveTier.extend(FLUID_TRANSFER);
        ITEM_TRANSFER = ConductiveTier.extend(ITEM_TRANSFER);
        for (ConductiveTier tier : ConductiveTier.values()) {
            FLUID_TRANSFER[tier.level] = 10000 + 5000 * (tier.level - ConductiveTier.RESONANT);
            ITEM_TRANSFER[tier.level] = 64;
        }
    }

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
