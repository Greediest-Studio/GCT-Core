package com.smd.gctcore.common.integration.celestial;

import com.brandon3055.draconicevolution.blocks.machines.CelestialManipulator;
import com.smd.gctcore.gctcore;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class BlockAdvancedCelestial extends CelestialManipulator {
    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileAdvancedCelestial();
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing side, float x, float y, float z) {
        if (!world.isRemote) {
            player.openGui(gctcore.INSTANCE, AdvancedCelestial.GUI_ID, world, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }
}
