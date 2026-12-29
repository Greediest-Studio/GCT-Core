package com.smd.gctcore.proxy;

import com.smd.gctcore.common.events.EventHooks;
import com.smd.gctcore.common.events.MoreTconBedrockHandler;
import com.smd.gctcore.common.events.NilfheimErosionHandler;
import com.smd.gctcore.common.events.TimeLockedSyncHandler;
import com.smd.gctcore.common.events.YmirForceHandler;
import com.smd.gctcore.common.integration.aether.AetherZephyrNameFix;
import com.smd.gctcore.common.integration.WorldDimensionIntegrations;
import com.smd.gctcore.common.integration.ThermalIntegrations;
import com.smd.gctcore.common.integration.extendedcrafting.ExtendedCraftingAutomation;
import com.smd.gctcore.common.integration.celestial.AdvancedCelestial;
import com.smd.gctcore.common.integration.extendedcrafting.ExtendedCraftingGuiHandler;
import com.smd.gctcore.common.integration.smeltery.AlloyControls;
import com.smd.gctcore.common.integration.astralsorcery.RadiantQuartzLiquefaction;
import com.smd.gctcore.common.integration.astralsorcery.AstralSorceryExpansion;
import com.smd.gctcore.common.integration.botania.DaisyPlacer;
import com.smd.gctcore.common.integration.top.GctTopPlugin;
import com.smd.gctcore.common.network.GctNetworkHandler;
import com.smd.gctcore.common.util.MaterialRenderingDebugHelper;
import com.smd.gctcore.misc.*;
import com.smd.gctcore.common.integration.mmce.BonsaiTreesRecipeAdapterRegistry;
import com.smd.gctcore.common.integration.mmce.NuclearCraftRecipeAdapterRegistry;
import com.smd.gctcore.common.integration.mmce.ThermalExpansionRecipeAdapterRegistry;
import com.smd.gctcore.common.world.AirportDim.DimensionTypeAirport;
import com.smd.gctcore.common.world.CrimsonTempleGenerator;
import com.smd.gctcore.common.world.NilfheimDim.DimensionTypeNilfheim;
import com.smd.gctcore.common.world.NothingnessDim.DimensionTypeNothingness;
import com.smd.gctcore.common.world.OrderCore.DimensionTypeOrderCore;
import com.smd.gctcore.common.world.ShadowberryCaveGenerator;
import com.smd.gctcore.common.world.AetherDiamondDungeonGenerator;
import com.smd.gctcore.common.world.biome.nilfheim.NilfheimBiomes;
import com.smd.gctcore.common.world.biome.jotunheim.JotunheimBiomes;
import com.smd.gctcore.common.world.jotunheim.JotunheimDimension;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLInterModComms;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import com.smd.gctcore.gctcore;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        ThermalIntegrations.preInit();
        GctNetworkHandler.init();
        PotionsItemRegistry.init();
        BlockRegistry.init();
        JotunheimBlocks.init();
        JotunheimWoodBlocks.init();
        YmirBlocks.init();
        ExtendedCraftingAutomation.init();
        AdvancedCelestial.init();
        NilfheimBiomes.init();
        JotunheimBiomes.init();
        // Mekanism upgrade types must exist before upgrade items are constructed
        if (Mods.MEKANISM.isLoading()) {
            com.smd.gctcore.common.integration.mekanism.GctMekanismUpgrades.init();
        }
        ItemRegistry.init();
        if (Mods.AS.isLoading()) {
            AstralSorceryExpansion.init();
        }
        EntityRegistrar.init();
        BlockRegistry.registerTileEntities();
        ExtendedCraftingAutomation.registerTileEntities();
        // 注册事件监听器
        MinecraftForge.EVENT_BUS.register(EventHooks.INSTANCE);
        MinecraftForge.EVENT_BUS.register(new NilfheimErosionHandler());
        MinecraftForge.EVENT_BUS.register(new TimeLockedSyncHandler());
        MinecraftForge.EVENT_BUS.register(new YmirForceHandler());
        MinecraftForge.EVENT_BUS.register(new BlockRegistry());
        MinecraftForge.EVENT_BUS.register(new JotunheimBlocks());
        MinecraftForge.EVENT_BUS.register(new JotunheimWoodBlocks());
        MinecraftForge.EVENT_BUS.register(new YmirBlocks());
        MinecraftForge.EVENT_BUS.register(new ItemRegistry());
        if (ExtendedCraftingAutomation.enabled()) {
            MinecraftForge.EVENT_BUS.register(new ExtendedCraftingAutomation());
        }
        if (AlloyControls.enabled()) {
            MinecraftForge.EVENT_BUS.register(new AlloyControls());
        }
        if (AlloyControls.enabled() || ExtendedCraftingAutomation.enabled() || AdvancedCelestial.enabled()) {
            NetworkRegistry.INSTANCE.registerGuiHandler(gctcore.INSTANCE, new ExtendedCraftingGuiHandler());
        }
        MinecraftForge.EVENT_BUS.register(new PotionsItemRegistry());
        MinecraftForge.EVENT_BUS.register(new SoundRegistry());
        MinecraftForge.EVENT_BUS.register(new EntityRegistrar());
        MinecraftForge.EVENT_BUS.register(new BonsaiTreesRecipeAdapterRegistry());
        MinecraftForge.EVENT_BUS.register(new NuclearCraftRecipeAdapterRegistry());
        MinecraftForge.EVENT_BUS.register(new ThermalExpansionRecipeAdapterRegistry());
        if(Mods.BOT.isLoading()){
            MinecraftForge.EVENT_BUS.register(new DaisyPlacer());
        }
        // MoreTcon 基岩挖掘限制，仅在 moretcon 存在时注册
        if (Mods.MORETCON.isLoading()) {
            MinecraftForge.EVENT_BUS.register(new MoreTconBedrockHandler());
        }

        DimensionManager.registerDimension(114514, DimensionTypeAirport.Airport);
        DimensionManager.registerDimension(-114514, DimensionTypeNothingness.nothingness);
        DimensionManager.registerDimension(103, DimensionTypeOrderCore.ordercore);
        DimensionManager.registerDimension(NilfheimBiomes.DIMENSION_ID, DimensionTypeNilfheim.NILFHEIM);
        JotunheimDimension.register();

        //注册世界生成器
        GameRegistry.registerWorldGenerator(new CrimsonTempleGenerator(), 0);
        GameRegistry.registerWorldGenerator(new ShadowberryCaveGenerator(), 0);
    }

    public void init(FMLInitializationEvent event) {
        NilfheimRecipes.init();
        JotunheimWoodBlocks.registerOreDictionary();
        JotunheimWoodRecipes.init();
        YmirBlocks.registerOreDictionary();
        YmirRecipes.init();
        WorldDimensionIntegrations.init();
        if (net.minecraftforge.fml.common.Loader.isModLoaded("aether_legacy")) {
            AetherDiamondDungeonGenerator.register();
        }
        if (net.minecraftforge.fml.common.Loader.isModLoaded("gct_additions")
                && net.minecraftforge.fml.common.Loader.isModLoaded("witherstormmod")) {
            com.smd.gctcore.common.integration.witherstorm.WitherStormCompatibility.configureSummoning();
            MinecraftForge.EVENT_BUS.register(new com.smd.gctcore.common.integration.witherstorm.WitherStormCompatibility());
        }
        if (Mods.TOP.isLoading()) {
            FMLInterModComms.sendFunctionMessage("theoneprobe", "getTheOneProbe", GctTopPlugin.class.getName());
        }
        if (Mods.AS.isLoading()) {
            RadiantQuartzLiquefaction.init();
            AstralSorceryExpansion.registerRecipes();
        }
    }

    public void postInit(FMLPostInitializationEvent event) {
        AetherZephyrNameFix.apply();
        MaterialRenderingDebugHelper.logMaterialShaderFixSummary();
    }

    public void triggerClientFullGc(EntityPlayer player, Item item) {
    }
}
