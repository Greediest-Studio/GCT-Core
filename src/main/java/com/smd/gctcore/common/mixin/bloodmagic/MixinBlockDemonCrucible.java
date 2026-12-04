package com.smd.gctcore.common.mixin.bloodmagic;

import WayofTime.bloodmagic.block.BlockDemonCrucible;
import WayofTime.bloodmagic.soul.IDemonWill;
import WayofTime.bloodmagic.tile.TileDemonCrucible;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockDemonCrucible.class)
public abstract class MixinBlockDemonCrucible {

    @Inject(method = "onBlockActivated", at = @At("HEAD"), cancellable = true)
    private void gctcore$insertDemonWill(World world, BlockPos pos, IBlockState state, EntityPlayer player,
            EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ,
            CallbackInfoReturnable<Boolean> cir) {
        ItemStack stack = player.getHeldItem(hand);
        if (player.isSneaking() || stack.isEmpty() || !(stack.getItem() instanceof IDemonWill)) {
            return;
        }

        TileEntity tile = world.getTileEntity(pos);
        if (!(tile instanceof TileDemonCrucible)) {
            return;
        }

        TileDemonCrucible crucible = (TileDemonCrucible) tile;
        if (!world.isRemote && crucible.getStackInSlot(0).isEmpty()) {
            crucible.setInventorySlotContents(0, stack.splitStack(1));
        }
        cir.setReturnValue(true);
    }
}
