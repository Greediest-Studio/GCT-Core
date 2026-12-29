package com.smd.gctcore.common.integration.celestial;

import com.brandon3055.draconicevolution.DraconicEvolution;
import com.smd.gctcore.Tags;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

public final class AdvancedCelestial {
    public static final int GUI_ID = 151;
    public static final ResourceLocation ID = new ResourceLocation(Tags.MOD_ID, "advanced_celestial_manipulator");
    private static Block block;

    public static boolean enabled() {
        return Loader.isModLoaded("draconicevolution") && Loader.isModLoaded("sereneseasons");
    }

    public static void init() {
        if (!enabled()) return;
        block = new BlockAdvancedCelestial().setRegistryName(ID)
                .setTranslationKey("gctcore.advanced_celestial_manipulator")
                .setCreativeTab(DraconicEvolution.tabBlocksItems).setHardness(5).setResistance(10);
        GameRegistry.registerTileEntity(TileAdvancedCelestial.class, ID);
        MinecraftForge.EVENT_BUS.register(new AdvancedCelestial());
    }

    public static Block block() {
        return block;
    }

    @SubscribeEvent
    public void registerBlock(RegistryEvent.Register<Block> event) {
        event.getRegistry().register(block);
    }

    @SubscribeEvent
    public void registerItem(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(new ItemBlock(block).setRegistryName(ID));
    }

}
