package com.smd.gctcore;

import com.smd.gctcore.common.optimization.SolarFluxAspectDeferrer;
import com.smd.gctcore.common.optimization.TinkerRecipeMemoryOptimizer;
import com.smd.gctcore.common.util.AdvancementResourceScope;
import com.smd.gctcore.proxy.CommonProxy;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.SidedProxy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import software.bernie.geckolib3.GeckoLib;

@Mod(
        modid = Tags.MOD_ID,
        name = Tags.MOD_NAME,
        version = Tags.VERSION,
        dependencies = "required-after:modularui;required-after:geckolib3;required-after:hooked;after:astralsorcery;after:appliedenergistics2;after:extendedcrafting;after:gct_additions;after:witherstormmod;after:thermalfoundation;after:thermalexpansion;after:thermaldynamics;after:thermalcultivation;after:thermalinnovation;after:tconstruct;after:draconicevolution;after:sereneseasons"
)
public class gctcore {

    public gctcore() {
        GeckoLib.initialize();
    }

    @Instance(Tags.MOD_ID)
    public static gctcore INSTANCE;

    @SidedProxy(
            clientSide = "com.smd.gctcore.proxy.ClientProxy",
            serverSide = "com.smd.gctcore.proxy.CommonProxy"
    )
    public static CommonProxy proxy;

    public static final Logger LOGGER = LogManager.getLogger(Tags.MOD_ID);

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }

    @EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        AdvancementResourceScope.closeStartupPool();
        SolarFluxAspectDeferrer.startOnLoadComplete();
        if (Loader.isModLoaded("tconstruct")) {
            TinkerRecipeMemoryOptimizer.clearRegistrationCaches();
        }
    }

}
