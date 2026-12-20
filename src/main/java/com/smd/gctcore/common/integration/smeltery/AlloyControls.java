package com.smd.gctcore.common.integration.smeltery;

import com.smd.gctcore.Tags;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public final class AlloyControls {
    public static final int GUI_ID = 150;

    public static boolean enabled() {
        return Loader.isModLoaded("tconstruct");
    }

    private final BlockAlloyControl blocker = create("alloy_blocker", true);
    private final BlockAlloyControl controller = create("alloy_controller", false);

    public AlloyControls() {
        GameRegistry.registerTileEntity(TileAlloyBlocker.class, new ResourceLocation(Tags.MOD_ID, "alloy_blocker"));
    }

    private static BlockAlloyControl create(String name, boolean blocker) {
        BlockAlloyControl block = new BlockAlloyControl(blocker);
        block.setRegistryName(Tags.MOD_ID, name);
        block.setTranslationKey(Tags.MOD_ID + "." + name);
        return block;
    }

    @SubscribeEvent
    public void registerBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().registerAll(blocker, controller);
    }

    @SubscribeEvent
    public void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(new ItemBlock(blocker).setRegistryName(blocker.getRegistryName()),
                new ItemBlock(controller).setRegistryName(controller.getRegistryName()));
    }

    @SubscribeEvent
    public void syncControllersOnChunkLoad(ChunkEvent.Load event) {
        World world = event.getWorld();
        if (world.isRemote) return;
        for (BlockPos pos : event.getChunk().getTileEntityMap().keySet()) {
            if (event.getChunk().getBlockState(pos).getBlock() == controller) {
                world.scheduleUpdate(pos, controller, 1);
            }
        }
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void registerModels(ModelRegistryEvent event) {
        ModelLoader.setCustomStateMapper(blocker, new StateMap.Builder().ignore(BlockAlloyControl.ACTIVE).build());
        for (Block block : new Block[] {blocker, controller}) {
            ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(block), 0,
                    new ModelResourceLocation(block.getRegistryName(), "inventory"));
        }
    }
}
