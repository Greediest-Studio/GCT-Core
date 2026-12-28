package com.smd.gctcore.common.mixin;

import com.smd.gctcore.common.config.GCTMixinConfig;
import net.minecraftforge.fml.common.Loader;
import zone.rong.mixinbooter.ILateMixinLoader;

import java.util.*;
import java.util.function.BooleanSupplier;

@SuppressWarnings("unused")
public class MixinConfig implements ILateMixinLoader {

    private static final Map<String, BooleanSupplier> MIXIN_CONFIGS = new LinkedHashMap<>();

    static {
        addMixinCFG("mixins.gctcore.ambientsounds.json",
                () -> modLoaded("ambientsounds") && GCTMixinConfig.enableAmbientSoundsBiomeCache);
        addModdedMixinCFG("mixins.gctcore.babymobs.json", "babymobs");
        addModdedMixinCFG("mixins.gctcore.aether.json", "aether_legacy");
        addMixinCFG("mixins.gctcore.thermalexpansion.aether.json",
                () -> modLoaded("aether_legacy") && modLoaded("thermalexpansion") && modLoaded("cofhcore"));
        addMixinCFG("mixins.gctcore.draconicevolution.aether.json",
                () -> modLoaded("aether_legacy") && modLoaded("draconicevolution"));
        addModdedMixinCFG("mixins.gctcore.battletowers.json", "battletowers");
        addModdedMixinCFG("mixins.gctcore.cyclopstek.json", "cyclopstek");
        addMixinCFG("mixins.gctcore.cyclops_truce.json",
                () -> modLoaded("cyclopstek") && modLoaded("iceandfire"));
        addMixinCFG("mixins.gctcore.iceandfire.json",
                () -> modLoaded("iceandfire") && modLoaded("gctstages"));
        addModdedMixinCFG("mixins.gctcore.iceandfire.mob.json", "iceandfire");
        addModdedMixinCFG("mixins.gctcore.additions.json", "additions");
        addModdedMixinCFG("mixins.gctcore.avaritia.json", "avaritia");
        addModdedMixinCFG("mixins.gctcore.spiceoflife.json", "spiceoflife");
        addModdedMixinCFG("mixins.gctcore.thaumicconcilium.memoryleak.json", "thaumicconcilium");
        addModdedMixinCFG("mixins.gctcore.raids.json", "raids");
        addModdedMixinCFG("mixins.gctcore.bountifulbaubles.json", "bountifulbaubles");
        addModdedMixinCFG("mixins.gctcore.hooked.json", "hooked");
        addModdedMixinCFG("mixins.gctcore.astralsorcery.json", "astralsorcery");
        addModdedMixinCFG("mixins.gctcore.tconstruct.json", "tconstruct");
        addMixinCFG("mixins.gctcore.tconstruct.oredictmelting.json",
                () -> modLoaded("tconstruct") && GCTMixinConfig.enableTinkerOredictMeltingOptimization);
        addMixinCFG("mixins.gctcore.tconstruct.recipes.json",
                () -> modLoaded("tconstruct")
                        && (GCTMixinConfig.enableTinkerRecipeMemoryOptimization
                        || GCTMixinConfig.hideTinkerClayCastToolPartsInJei));
        addModdedMixinCFG("mixins.gctcore.biomesoplenty.json", "biomesoplenty");
        addModdedMixinCFG("mixins.gctcore.enderstorage.json", "enderstorage");
        addModdedMixinCFG("mixins.gctcore.enderutilities.json", "enderutilities");
        addModdedMixinCFG("mixins.gctcore.extrabotany.json", "extrabotany");
        addModdedMixinCFG("mixins.gctcore.abyssalcraft.json", "abyssalcraft");
        addModdedMixinCFG("mixins.gctcore.moretcon.json", "moretcon");
        addModdedMixinCFG("mixins.gctcore.industrialforegoing.json", "industrialforegoing");
        addModdedMixinCFG("mixins.gctcore.bloodmagic.json", "bloodmagic");
        addMixinCFG("mixins.gctcore.bloodarsenal.json",
                () -> modLoaded("bloodarsenal") && modLoaded("tconstruct"));
        addModdedMixinCFG("mixins.gctcore.pewter.json", "pewter");
        addModdedMixinCFG("mixins.gctcore.ToroHUD.json", "torohud");
        addModdedMixinCFG("mixins.gctcore.thaumicrestoration.json", "thaumicrestoration");
        addModdedMixinCFG("mixins.gctcore.enderio.json","enderio");
        addModdedMixinCFG("mixins.gctcore.endertweaker.json","endertweaker");
        addModdedMixinCFG("mixins.gctcore.probezs.json", "probezs");
        addModdedMixinCFG("mixins.gctcore.pvj.json", "pvj");
        addModdedMixinCFG("mixins.gctcore.sfm.json", "superfactorymanager");
        addModdedMixinCFG("mixins.gctcore.thaumicadditions.json","thaumicadditions");
        addModdedMixinCFG("mixins.gctcore.nuclearcraft.json", "nuclearcraft");
        addMixinCFG("mixins.gctcore.customloadingscreen.json",
                () -> modLoaded("customloadingscreen") && GCTMixinConfig.enableCustomLoadingScreenResourceReloadOptimization);
        addMixinCFG("mixins.gctcore.geckolib.json",
                () -> modLoaded("geckolib3") && GCTMixinConfig.enableGeckoHierarchyIndex);
        addMixinCFG("mixins.gctcore.jaopca.json",
                () -> modLoaded("jaopca") && GCTMixinConfig.enableJAOPCAResourceCache);
        addMixinCFG("mixins.gctcore.ingameinfoxml.json",
                () -> modLoaded("ingameinfoxml") && GCTMixinConfig.enableIGIItemCacheOptimization);
        addMixinCFG("mixins.gctcore.ingameinfoxml.overlay.json",
                () -> modLoaded("ingameinfoxml") && GCTMixinConfig.enableIGIDuplicateOverlayFix);
        addModdedMixinCFG("mixins.gctcore.oceanicexpanse.json", "oe");
        addModdedMixinCFG("mixins.gctcore.simplesmelteryaccelerator.json","simplesmelteryaccelerator");
        addModdedMixinCFG("mixins.gctcore.whimcraft.json", "whimcraft");
        addModdedMixinCFG("mixins.gctcore.konkrete.json","konkrete");
        addModdedMixinCFG("mixins.gctcore.fancymenu.json", "fancymenu");
        addModdedMixinCFG("mixins.gctcore.musictriggers.json", "musictriggers");
        addModdedMixinCFG("mixins.gctcore.theimpossiblelibrary.json", "theimpossiblelibrary");
        addModdedMixinCFG("mixins.gctcore.forbiddenmagicre.json", "forbiddenmagicre");
        addModdedMixinCFG("mixins.gctcore.quark.json", "quark");
        addModdedMixinCFG("mixins.gctcore.hei.json", "jei");
        addMixinCFG("mixins.gctcore.extratrees.jei.json",
                () -> modLoaded("extratrees") && modLoaded("jei") && GCTMixinConfig.enableJEIStartupOptimizations);
        addMixinCFG("mixins.gctcore.tcomplement.jei.json",
                () -> modLoaded("tcomplement") && modLoaded("jei") && GCTMixinConfig.enableJEIStartupOptimizations);
        addMixinCFG("mixins.gctcore.thermalexpansion.jei.categories.json",
                () -> modLoaded("thermalexpansion") && modLoaded("jei"));
        addModdedMixinCFG("mixins.gctcore.thermalfoundation.json", "thermalfoundation");
        addMixinCFG("mixins.gctcore.thermalexpansion.recycling.json",
                () -> modLoaded("thermalexpansion") && modLoaded("thermalfoundation"));
        addMixinCFG("mixins.gctcore.thermalexpansion.conductive.json",
                () -> modLoaded("thermalexpansion") && modLoaded("thermalfoundation") && modLoaded("cofhcore"));
        addMixinCFG("mixins.gctcore.thermaldynamics.tiers.json",
                () -> modLoaded("thermaldynamics") && modLoaded("thermalfoundation") && modLoaded("cofhcore"));
        addMixinCFG("mixins.gctcore.thermalinnovation.tiers.json",
                () -> modLoaded("thermalinnovation") && modLoaded("thermalfoundation") && modLoaded("cofhcore"));
        addMixinCFG("mixins.gctcore.forestry.json", () -> modLoaded("forestry") && modLoaded("jei"));
        addMixinCFG("mixins.gctcore.smelteryio.json", () -> modLoaded("smelteryio") && modLoaded("jei"));
        addMixinCFG("mixins.gctcore.embers.json", () -> modLoaded("embers") && modLoaded("jei"));
        addMixinCFG("mixins.gctcore.mmceaddons.json",
                () -> modLoaded("modularmachineryaddons") && modLoaded("jei"));
        addMixinCFG("mixins.gctcore.ae2.json",
                () -> modLoaded("appliedenergistics2") && GCTMixinConfig.enableAE2CraftingRecipeCache);
        addMixinCFG("mixins.gctcore.ae2polymorph.json",
                () -> modLoaded("appliedenergistics2") && modLoaded("polymorph_legacy")
                        && GCTMixinConfig.enableAE2CraftingRecipeCache);
        addMixinCFG("mixins.gctcore.ae2reid.json",
                () -> modLoaded("appliedenergistics2") && modLoaded("jeid"));
        addMixinCFG("mixins.gctcore.randomcomplement.json",
                () -> modLoaded("appliedenergistics2") && modLoaded("random_complement")
                        && GCTMixinConfig.enableRandomComplementTerminalSortOptimization);
        addMixinCFG("mixins.gctcore.fluxapplied.json",
                () -> modLoaded("appliedenergistics2") && modLoaded("flux_applied"));
        addModdedMixinCFG("mixins.gctcore.botaniaapplie.json", "botania_applie");
        addModdedMixinCFG("mixins.gctcore.botania.json", "botania");
        addModdedMixinCFG("mixins.gctcore.botaniverse.json", "botaniverse");
        addModdedMixinCFG("mixins.gctcore.betterendforge.json", "betterendforge");
        addModdedMixinCFG("mixins.gctcore.defaultworldgenerator.json", "defaultworldgenerator-port");
        addModdedMixinCFG("mixins.gctcore.theoneprobe.json", "theoneprobe");
        addMixinCFG("mixins.gctcore.topalldependents.thermalexpansion.json",
                () -> modLoaded("topalldependents") && modLoaded("theoneprobe") && modLoaded("thermalexpansion")
                        && modLoaded("thermalfoundation") && modLoaded("cofhcore"));
        addModdedMixinCFG("mixins.gctcore.mekanism.json", "mekanism");
        addModdedMixinCFG("mixins.gctcore.mekceumoremachine.json", "mekceumoremachine");
        addModdedMixinCFG("mixins.gctcore.quantumthings.json", "randomthings");
        addModdedMixinCFG("mixins.gctcore.projecte.json", "projecte");
        addModdedMixinCFG("mixins.gctcore.cyclic.json", "cyclic");
        addModdedMixinCFG("mixins.gctcore.dungeonsmod.json", "dungeonsmod");
        addModdedMixinCFG("mixins.gctcore.dungeonadditions.json", "da");
        addModdedMixinCFG("mixins.gctcore.scalingguis.json", "scalingguis");
        addModdedMixinCFG("mixins.gctcore.neofontrender.json", "neofontrender_ui_enhancements");
        addModdedMixinCFG("mixins.gctcore.mousetweaks.json", "mousetweaks");
        if(GCTMixinConfig.enableMixinItemToolSceptre) {
            addModdedMixinCFG("mixins.gctcore.tconevo.json", "tconevo");
        }
        addMixinCFG("mixins.gctcore.twilightforest.json",
                () -> modLoaded("twilightforest") && (modLoaded("gct_additions") || modLoaded("gctcore") || modLoaded("gct_mobs")));
        addModdedMixinCFG("mixins.gctcore.ftbquests.json", "ftbquests");
        addModdedMixinCFG("mixins.gctcore.retrosophisticatedbackpacks.json", "retro_sophisticated_backpacks");
        addMixinCFG("mixins.gctcore.witherstorm.json",
                () -> modLoaded("ftbquests") && modLoaded("witherstormmod") && modLoaded("gct_additions"));
        addMixinCFG("mixins.gctcore.orderguardian.json",
                () -> modLoaded("draconicevolution") && modLoaded("gct_additions"));
        addMixinCFG("mixins.gctcore.hammercore.json",
                () -> modLoaded("hammercore") && GCTMixinConfig.disableHammerLibLinkRepository);
        addModdedMixinCFG("mixins.gctcore.hammercore.chat.json", "hammercore");
        addMixinCFG("mixins.gctcore.compactmachines3.json",
                () -> modLoaded("compactmachines3") && GCTMixinConfig.enableCompactMachinesASMDataCleanup);
        addMixinCFG("mixins.gctcore.astralsorcery.perktree.json",
                () -> modLoaded("astralsorcery") && GCTMixinConfig.enableAstralPerkTreeLazyBuffers);
        addMixinCFG("mixins.gctcore.betternether.json",
                () -> modLoaded("betternether") && GCTMixinConfig.enableBetterNetherCityLazyCache);
        addMixinCFG("mixins.gctcore.lostcities.json",
                () -> modLoaded("lostcities") && (modLoaded("jeid") || modLoaded("neid"))
                        && GCTMixinConfig.enableLostCitiesREIDFix);
        addMixinCFG("mixins.gctcore.netherex.json",
                () -> modLoaded("netherex") && GCTMixinConfig.enableNetherExVillageDataNegativeCache);
        addMixinCFG("mixins.gctcore.zenrecipereloading.json",
                () -> modLoaded("zenrecipereloading") && modLoaded("bloodmagic")
                        && GCTMixinConfig.enableZenRecipeReloadingBloodMagicFix);
        addMixinCFG("mixins.gctcore.farmersfuturedelight.json",
                () -> modLoaded("farmers_future_delight")
                        && GCTMixinConfig.enableFFDRawOreOreDictFix);
        addModdedMixinCFG("mixins.gctcore.farmersfuturedelight.raid.json", "farmers_future_delight");
        addMixinCFG("mixins.gctcore.farmersfuturedelight.torchmaster.json",
                () -> modLoaded("farmers_future_delight") && modLoaded("torchmaster")
                        && GCTMixinConfig.enableFFDPhantomMegaTorchProtection);
        addMixinCFG("mixins.gctcore.extrautils2.json",
                () -> modLoaded("extrautils2")
                        && GCTMixinConfig.enableExtraUtils2OreDictOptimization);
        addMixinCFG("mixins.gctcore.zenutils.json",
                () -> modLoaded("zenutils")
                        && GCTMixinConfig.enableReadOnlyZipFileSystem);
        addMixinCFG("mixins.gctcore.zenutils.classnames.json",
                () -> modLoaded("zenutils") && modLoaded("crafttweaker"));
        addMixinCFG("mixins.gctcore.codechickenlib.json",
                () -> modLoaded("codechickenlib")
                        && GCTMixinConfig.enableReadOnlyZipFileSystem);
        addMixinCFG("mixins.gctcore.reccomplex.json",
                () -> modLoaded("reccomplex")
                        && GCTMixinConfig.enableReadOnlyZipFileSystem);
        addMixinCFG("mixins.gctcore.jaopca.config.json",
                () -> modLoaded("jaopca")
                        && GCTMixinConfig.enableJAOPCASkipUnchangedConfigWrite);
        addMixinCFG("mixins.gctcore.solarflux.json",
                () -> modLoaded("solarflux") && modLoaded("thaumcraft")
                        && GCTMixinConfig.enableSolarFluxAsyncThaumcraftAspects);
        addMixinCFG("mixins.gctcore.thermalexpansion.sawmill.json",
                () -> modLoaded("thermalexpansion")
                        && GCTMixinConfig.enableThermalExpansionSawmillOptimization);
        addMixinCFG("mixins.gctcore.astralsorcery.preload.json",
                () -> modLoaded("astralsorcery")
                        && GCTMixinConfig.enableAstralPreInitReloadSkip);
        addMixinCFG("mixins.gctcore.thebetweenlands.json",
                () -> modLoaded("thebetweenlands")
                        && GCTMixinConfig.enableBetweenlandsSteepingPotTooltipOptimization);
        addMixinCFG("mixins.gctcore.thebetweenlands.tooltip.json",
                () -> modLoaded("thebetweenlands")
                        && GCTMixinConfig.enableBetweenlandsTooltipOptimization);
        addMixinCFG("mixins.gctcore.endercore.json",
                () -> modLoaded("endercore")
                        && GCTMixinConfig.enableEnderCoreTooltipOptimization);
        addMixinCFG("mixins.gctcore.enderio.tooltip.json",
                () -> modLoaded("enderio")
                        && GCTMixinConfig.enableEnderCoreTooltipOptimization);
        addMixinCFG("mixins.gctcore.evilcraft.json",
                () -> modLoaded("evilcraft")
                        && GCTMixinConfig.enableEvilCraftBroomTooltipOptimization);
        addMixinCFG("mixins.gctcore.bookshelf.json",
                () -> modLoaded("bookshelf")
                        && GCTMixinConfig.enableItemStagesLookupOptimization);
        addMixinCFG("mixins.gctcore.itemstages.json",
                () -> modLoaded("itemstages") && modLoaded("bookshelf")
                        && GCTMixinConfig.enableItemStagesLookupOptimization);
        addMixinCFG("mixins.gctcore.modtweaker.json",
                () -> modLoaded("modtweaker") && modLoaded("tconstruct")
                        && GCTMixinConfig.enableModTweakerCastingOptimization);
        addMixinCFG("mixins.gctcore.crafttweaker.json",
                () -> modLoaded("crafttweaker")
                        && GCTMixinConfig.enableCraftTweakerRecipeRemovalOptimization);
        addMixinCFG("mixins.gctcore.thaumcraft.json",
                () -> modLoaded("thaumcraft")
                        && GCTMixinConfig.enableThaumcraftCraftingAspectIndex);
        addMixinCFG("mixins.gctcore.unidict.json",
                () -> modLoaded("unidict")
                        && GCTMixinConfig.enableUniDictRegexOptimization);
        addMixinCFG("mixins.gctcore.thebetweenlands.recipes.json",
                () -> modLoaded("thebetweenlands")
                        && GCTMixinConfig.enableBetweenlandsRecipeConflictOptimization);
        addMixinCFG("mixins.gctcore.nuclearcraft.fluids.json",
                () -> modLoaded("nuclearcraft")
                        && GCTMixinConfig.enableNuclearCraftValidFluidsOptimization);
        addMixinCFG("mixins.gctcore.chiselsandbits.json",
                () -> modLoaded("chiselsandbits")
                        && GCTMixinConfig.enableChiselsAndBitsReflectionCache);
        addMixinCFG("mixins.gctcore.base.json",
                () -> modLoaded("base")
                        && GCTMixinConfig.enableDirectoryResourcePackOptimization);
        addMixinCFG("mixins.gctcore.resourceloader.json",
                () -> modLoaded("resourceloader")
                        && GCTMixinConfig.enableDirectoryResourcePackOptimization);
        addMixinCFG("mixins.gctcore.headcrumbs.json",
                () -> modLoaded("headcrumbs")
                        && GCTMixinConfig.enableHeadcrumbsVIPScanOptimization);
        addMixinCFG("mixins.gctcore.isorropia.json",
                () -> modLoaded("isorropia")
                        && GCTMixinConfig.enableIsorropiaOreDictOptimization);
        addMixinCFG("mixins.gctcore.zenutils.logger.json",
                () -> modLoaded("zenutils")
                        && GCTMixinConfig.enableZenUtilsLoggerOptimization);
        addMixinCFG("mixins.gctcore.lycanitesmobs.json",
                () -> modLoaded("lycanitesmobs")
                        && GCTMixinConfig.enableLycanitesLazyObjModels);
        addModdedMixinCFG("mixins.gctcore.lycanitesmobs.spawn.json", "lycanitesmobs");
        addMixinCFG("mixins.gctcore.abyssalcraft.necro.json",
                () -> modLoaded("abyssalcraft")
                        && GCTMixinConfig.enableAbyssalCraftNecroVerifyOptimization);
        addMixinCFG("mixins.gctcore.endreborn.json",
                () -> modLoaded("endreborn")
                        && GCTMixinConfig.enableEndRebornCascadingFix);
    }

    @Override
    public List<String> getMixinConfigs() {
        return new ArrayList<>(MIXIN_CONFIGS.keySet());
    }

    @Override
    public boolean shouldMixinConfigQueue(final String mixinConfig) {
        BooleanSupplier supplier = MIXIN_CONFIGS.get(mixinConfig);
        if (supplier == null) {
            return false;
        }
        return supplier.getAsBoolean();
    }

    private static boolean modLoaded(final String modID) {
        return Loader.isModLoaded(modID);
    }

    private static void addModdedMixinCFG(final String mixinConfig, final String modID) {
        MIXIN_CONFIGS.put(mixinConfig, () -> modLoaded(modID));
    }

    private static void addMixinCFG(final String mixinConfig, final BooleanSupplier conditions) {
        MIXIN_CONFIGS.put(mixinConfig, conditions);
    }

}
