package com.smd.gctcore.misc;

import com.smd.gctcore.common.config.GCTMixinConfig;
import com.smd.gctcore.common.items.*;
import com.smd.gctcore.common.items.abyssalcraft.PotentialEnergyCanisterItem;
import com.smd.gctcore.common.items.bloodmagic.soulgem.SoulGem;
import com.smd.gctcore.common.items.botania.ItemAlfSpark;
import com.smd.gctcore.common.items.botania.ItemGaiaSpark;
import com.smd.gctcore.common.items.botania.ItemJoetunheimSpark;
import com.smd.gctcore.common.items.botania.ItemNidavellirSpark;
import com.smd.gctcore.common.items.botania.ItemVanaheimSpark;
import com.smd.gctcore.common.items.draconicevolution.ChaoticFluxCapacitor;
import com.smd.gctcore.common.items.draconicevolution.FrostburnFluxCapacitor;
import com.smd.gctcore.common.items.draconicevolution.OrderedFluxCapacitor;
import com.smd.gctcore.common.items.mekanism.ItemEnergyMk2Upgrade;
import com.smd.gctcore.common.items.mekanism.ItemMinerRangeUpgrade;
import com.smd.gctcore.common.items.mekanism.ItemMiningLevelUpgrade;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

public class ItemRegistry {

    public static ChaoticFluxCapacitor CHAOTIC_FLUX_CAPACITOR;
    public static OrderedFluxCapacitor ORDERED_FLUX_CAPACITOR;
    public static FrostburnFluxCapacitor FROSTBURN_FLUX_CAPACITOR;
    public static Item ITEM_SOUL_GEM;
    public static Item CRIMSON_ANCHOR;
    public static Item ALF_SPARK;
    public static Item GAIA_SPARK;
    public static Item JOETUNHEIM_SPARK;
    public static Item NIDAVELLIR_SPARK;
    public static Item VANAHEIM_SPARK;
    public static Item RAW_QUARTZ;
    public static Item SHAPED_QUARTZ;
    public static Item APATHY_INGOT;
    public static Item IMAGINATIVE_SNOWBALL;
    public static Item CLOUD_SACRIFICIAL_EYE;
    public static Item BIRD_OF_EDWIN;
    public static Item TIME_ADJUSTER;
    public static Item RAINBOW_GENERATOR_VOUCHER;
    public static Item FULL_GC_TRIGGER;
    public static Item DIAMOND_DUNGEON_KEY;
    public static Item HIGHFIELD_GEM;
    public static Item GIANT_SPIRIT_DUST;
    public static ItemGiantTalisman GIANT_TALISMAN;
    public static Item MINING_LEVEL_UPGRADE;
    public static Item ENERGY_MK2_UPGRADE;
    public static Item MINER_RANGE_UPGRADE;
    public static Item VOID_HOOK;
    public static Item DAMAGE_TRACE;
    public static final List<PotentialEnergyCanisterItem> POTENTIAL_ENERGY_CANISTERS = new ArrayList<>();

    public static void init() {
        CHAOTIC_FLUX_CAPACITOR = new ChaoticFluxCapacitor();
        ORDERED_FLUX_CAPACITOR = new OrderedFluxCapacitor();
        FROSTBURN_FLUX_CAPACITOR = new FrostburnFluxCapacitor();
        ITEM_SOUL_GEM = new SoulGem();
        CRIMSON_ANCHOR = new CrimsonAnchorItem();
        ALF_SPARK = new ItemAlfSpark();
        GAIA_SPARK = new ItemGaiaSpark();
        JOETUNHEIM_SPARK = new ItemJoetunheimSpark();
        NIDAVELLIR_SPARK = new ItemNidavellirSpark();
        VANAHEIM_SPARK = new ItemVanaheimSpark();
        RAW_QUARTZ = new RawQuartzItem();
        SHAPED_QUARTZ = new ShapedQuartzItem();
        APATHY_INGOT = new Item()
                .setRegistryName("apathy_ingot")
                .setTranslationKey("gctcore.apathy_ingot")
                .setCreativeTab(CreativeTabs.MATERIALS);
        IMAGINATIVE_SNOWBALL = new ImaginativeSnowballItem();
        CLOUD_SACRIFICIAL_EYE = new Item()
                .setRegistryName("cloud_sacrificial_eye")
                .setTranslationKey("gctcore.cloud_sacrificial_eye")
                .setCreativeTab(CreativeTabs.MISC)
                .setMaxStackSize(16);
        BIRD_OF_EDWIN = new BirdOfEdwin();
        TIME_ADJUSTER = new TimeAdjusterItem();
        RAINBOW_GENERATOR_VOUCHER = new RainbowGeneratorVoucherItem();
        FULL_GC_TRIGGER = new FullGcItem();
        DIAMOND_DUNGEON_KEY = new Item()
                .setRegistryName("diamond_dungeon_key")
                .setTranslationKey("gctcore.diamond_dungeon_key")
                .setCreativeTab(CreativeTabs.MISC)
                .setMaxStackSize(1);
        HIGHFIELD_GEM = new Item()
                .setRegistryName("highfield_gem")
                .setTranslationKey("gctcore.highfield_gem")
                .setCreativeTab(CreativeTabs.MATERIALS);
        GIANT_SPIRIT_DUST = new Item()
                .setRegistryName("giant_spirit_dust")
                .setTranslationKey("gctcore.giant_spirit_dust")
                .setCreativeTab(CreativeTabs.MATERIALS);
        GIANT_TALISMAN = new ItemGiantTalisman();
        if (Loader.isModLoaded("hooked")) {
            VOID_HOOK = new VoidHookItem();
        }
        if (GCTMixinConfig.enableDamageTrace) {
            DAMAGE_TRACE = new DamageTraceItem();
        }
        if (Loader.isModLoaded("abyssalcraft") && Loader.isModLoaded("baubles")) {
            for (PotentialEnergyCanisterItem.Tier tier : PotentialEnergyCanisterItem.Tier.values()) {
                POTENTIAL_ENERGY_CANISTERS.add(new PotentialEnergyCanisterItem(tier));
            }
        }
        OreDictionary.registerOre("gemHighfield", HIGHFIELD_GEM);
        if (Loader.isModLoaded("mekanism")) {
            MINING_LEVEL_UPGRADE = new ItemMiningLevelUpgrade();
            ENERGY_MK2_UPGRADE = new ItemEnergyMk2Upgrade();
            MINER_RANGE_UPGRADE = new ItemMinerRangeUpgrade();
        }
    }

    @SubscribeEvent
    public void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(
                CHAOTIC_FLUX_CAPACITOR,
                ORDERED_FLUX_CAPACITOR,
                FROSTBURN_FLUX_CAPACITOR,
                ITEM_SOUL_GEM,
                CRIMSON_ANCHOR,
                ALF_SPARK,
                GAIA_SPARK,
                JOETUNHEIM_SPARK,
                NIDAVELLIR_SPARK,
                VANAHEIM_SPARK,
                RAW_QUARTZ,
                SHAPED_QUARTZ,
                APATHY_INGOT,
                IMAGINATIVE_SNOWBALL,
                CLOUD_SACRIFICIAL_EYE,
                BIRD_OF_EDWIN,
                TIME_ADJUSTER,
                RAINBOW_GENERATOR_VOUCHER,
                FULL_GC_TRIGGER,
                DIAMOND_DUNGEON_KEY,
                HIGHFIELD_GEM,
                GIANT_SPIRIT_DUST,
                GIANT_TALISMAN
        );
        if (MINING_LEVEL_UPGRADE != null) {
            event.getRegistry().register(MINING_LEVEL_UPGRADE);
        }
        if (ENERGY_MK2_UPGRADE != null) {
            event.getRegistry().register(ENERGY_MK2_UPGRADE);
        }
        if (MINER_RANGE_UPGRADE != null) {
            event.getRegistry().register(MINER_RANGE_UPGRADE);
        }
        if (VOID_HOOK != null) {
            event.getRegistry().register(VOID_HOOK);
        }
        if (DAMAGE_TRACE != null) {
            event.getRegistry().register(DAMAGE_TRACE);
        }
        POTENTIAL_ENERGY_CANISTERS.forEach(event.getRegistry()::register);
    }
}
