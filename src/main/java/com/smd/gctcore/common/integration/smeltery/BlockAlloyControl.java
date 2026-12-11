package com.smd.gctcore.common.integration.smeltery;

import com.smd.gctcore.gctcore;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import slimeknights.tconstruct.library.TinkerRegistry;
import slimeknights.tconstruct.smeltery.tileentity.TileSmeltery;
import slimeknights.tconstruct.smeltery.tileentity.TileSmelteryComponent;

public final class BlockAlloyControl extends BlockContainer {
    private final boolean blocker;

    BlockAlloyControl(boolean blocker) {
        super(Material.ROCK);
        this.blocker = blocker;
        setCreativeTab(TinkerRegistry.tabSmeltery);
        setHardness(3F);
        setResistance(20F);
        setSoundType(SoundType.METAL);
        setHarvestLevel("pickaxe", 0);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return blocker ? new TileAlloyBlocker() : new TileSmelteryComponent();
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.MODEL;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!blocker) return false;
        if (!world.isRemote) {
            player.openGui(gctcore.INSTANCE, AlloyControls.GUI_ID, world, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }

    @Override
    public void onBlockPlacedBy(World world, BlockPos pos, IBlockState state, EntityLivingBase placer,
                                ItemStack stack) {
        super.onBlockPlacedBy(world, pos, state, placer, stack);
        if (world.isRemote) return;
        TileEntity tile = world.getTileEntity(pos);
        if (!(tile instanceof TileSmelteryComponent)) return;
        TileSmelteryComponent component = (TileSmelteryComponent) tile;
        for (EnumFacing face : EnumFacing.VALUES) {
            BlockPos neighborPos = pos.offset(face);
            if (!world.isBlockLoaded(neighborPos)) continue;
            TileEntity neighbor = world.getTileEntity(neighborPos);
            if (neighbor instanceof TileSmeltery) {
                ((TileSmeltery) neighbor).notifyChange(component, pos);
            } else if (neighbor instanceof TileSmelteryComponent) {
                ((TileSmelteryComponent) neighbor).notifyMasterOfChange();
            }
            if (component.getHasMaster()) break;
        }
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity tile = world.getTileEntity(pos);
        super.breakBlock(world, pos, state);
        if (!world.isRemote && tile instanceof TileSmelteryComponent) {
            ((TileSmelteryComponent) tile).notifyMasterOfChange();
        }
    }
}
