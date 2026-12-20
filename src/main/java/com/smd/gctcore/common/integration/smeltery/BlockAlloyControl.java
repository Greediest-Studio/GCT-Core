package com.smd.gctcore.common.integration.smeltery;

import com.smd.gctcore.gctcore;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import slimeknights.tconstruct.library.TinkerRegistry;
import slimeknights.tconstruct.smeltery.tileentity.TileSmeltery;
import slimeknights.tconstruct.smeltery.tileentity.TileSmelteryComponent;

import java.util.Random;

public final class BlockAlloyControl extends BlockContainer {
    static final PropertyBool ACTIVE = PropertyBool.create("active");
    private final boolean blocker;

    BlockAlloyControl(boolean blocker) {
        super(Material.ROCK);
        this.blocker = blocker;
        setDefaultState(blockState.getBaseState().withProperty(ACTIVE, false));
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
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, ACTIVE);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(ACTIVE, !blocker && (meta & 1) != 0);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(ACTIVE) ? 1 : 0;
    }

    @Override
    public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos) {
        return state.getValue(ACTIVE) ? 9 : 0;
    }

    @Override
    public void onBlockAdded(World world, BlockPos pos, IBlockState state) {
        super.onBlockAdded(world, pos, state);
        if (!blocker && !world.isRemote) {
            world.scheduleUpdate(pos, this, 1);
        }
    }

    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos fromPos) {
        super.neighborChanged(state, world, pos, block, fromPos);
        updateActiveState(world, pos, state);
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
        updateActiveState(world, pos, state);
    }

    private void updateActiveState(World world, BlockPos pos, IBlockState state) {
        if (blocker || world.isRemote) return;
        boolean powered = world.isBlockPowered(pos);
        if (state.getValue(ACTIVE) != powered) {
            world.setBlockState(pos, state.withProperty(ACTIVE, powered), 2);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random random) {
        if (!state.getValue(ACTIVE)) return;
        for (EnumFacing face : EnumFacing.VALUES) {
            if (world.getBlockState(pos.offset(face)).isOpaqueCube()) continue;

            double x = pos.getX() + particleOffset(face.getXOffset(), random);
            double y = pos.getY() + particleOffset(face.getYOffset(), random);
            double z = pos.getZ() + particleOffset(face.getZOffset(), random);
            world.spawnParticle(EnumParticleTypes.REDSTONE, x, y, z, 0, 0, 0);
        }
    }

    private static double particleOffset(int faceOffset, Random random) {
        return faceOffset == 0 ? 0.5D + (random.nextDouble() - 0.5D) * 0.25D : 0.5D + faceOffset * 0.51D;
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
