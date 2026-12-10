package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import cofh.thermalfoundation.item.ItemUpgrade;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;

@Mixin(value = ItemUpgrade.class, remap = false)
abstract class MixinUpgradeItem {
    @Inject(method = "onItemUseFirst", at = @At("HEAD"), cancellable = true, require = 1)
    private void gctcore$limitConductiveUse(EntityPlayer player, World world, BlockPos pos, EnumFacing face,
            float x, float y, float z, EnumHand hand, CallbackInfoReturnable<EnumActionResult> cir) {
        int meta = player.getHeldItem(hand).getMetadata();
        if (!ConductiveTier.isKit(meta)) return;
        TileEntity tile = world.getTileEntity(pos);
        if (!ConductiveTier.supports(tile) || ((cofh.core.block.TileAugmentableSecure) tile).isCreative) {
            cir.setReturnValue(EnumActionResult.PASS);
        }
    }
}
