package com.smd.gctcore.common.mixin.twilightforest;

import net.minecraft.block.BlockLeaves;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import twilightforest.block.BlockTFLeaves;
import twilightforest.block.BlockTFMagicLeaves;
import twilightforest.block.BlockTFMagicLog;

@Mixin({BlockTFLeaves.class, BlockTFMagicLeaves.class})
public abstract class MixinBlockTFLeafRendering extends BlockLeaves {
    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    // 旧补丁的侧面钩子 SRG 名有误；这里覆盖 1.12.2 实际调用的方法。
    @Override
    public boolean shouldSideBeRendered(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        IBlockState neighbor = world.getBlockState(pos.offset(side));
        if (neighbor.getBlock() != this) {
            return true;
        }
        IProperty<?> variant = state.getBlock() instanceof BlockTFLeaves ? BlockTFLeaves.VARIANT : BlockTFMagicLog.VARIANT;
        return state.getValue(variant) != neighbor.getValue(variant);
    }
}
