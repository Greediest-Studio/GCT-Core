package com.smd.gctcore.common.integration.thermaldynamics;

import cofh.core.util.helpers.RecipeHelper;
import cofh.thermaldynamics.duct.attachments.filter.FilterLogic;
import cofh.thermaldynamics.duct.attachments.servo.ServoBase;
import cofh.thermaldynamics.duct.attachments.servo.ServoFluid;
import cofh.thermaldynamics.duct.attachments.servo.ServoItem;
import cofh.thermaldynamics.item.ItemFilter;
import cofh.thermaldynamics.item.ItemRetriever;
import cofh.thermaldynamics.item.ItemServo;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import java.util.Arrays;
import net.minecraft.init.Items;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class ThermalDynamicsIntegration {
    private static boolean tierTablesConfigured;

    private ThermalDynamicsIntegration() {}

    public static void ensureTierTablesConfigured() {
        if (tierTablesConfigured) return;
        tierTablesConfigured = true;
        ItemServo.rarity = extendRarity(ItemServo.rarity);
        ItemFilter.rarity = extendRarity(ItemFilter.rarity);
        ItemRetriever.rarity = extendRarity(ItemRetriever.rarity);
        configureRedstone();
        configureItemTransfer();
        configureFluidTransfer();
        configureFilters();
    }

    public static void init() {
        ensureTierTablesConfigured();
        MinecraftForge.EVENT_BUS.register(new ThermalDynamicsIntegration());
    }

    private static EnumRarity[] extendRarity(EnumRarity[] original) {
        EnumRarity[] extended = Arrays.copyOf(original, ConductiveTier.MAX_LEVEL + 1);
        Arrays.fill(extended, ConductiveTier.FIRST_LEVEL, extended.length, EnumRarity.RARE);
        return extended;
    }

    private static void configureRedstone() {
        ServoBase.NAMES = Arrays.copyOf(ServoBase.NAMES, ConductiveTier.MAX_LEVEL + 1);
        ServoBase.NAMES[5] = "conductive";
        ServoBase.NAMES[6] = "crystalline";
        ServoBase.NAMES[7] = "thermal_entropy";
        ServoBase.redstoneControl = Arrays.copyOf(ServoBase.redstoneControl, ServoBase.NAMES.length);
        Arrays.fill(ServoBase.redstoneControl, ConductiveTier.FIRST_LEVEL, ServoBase.NAMES.length, true);
    }

    private static void configureItemTransfer() {
        ServoItem.range = ConductiveTier.extend(ServoItem.range);
        ServoItem.maxSize = ConductiveTier.extend(ServoItem.maxSize);
        ServoItem.tickDelays = ConductiveTier.extend(ServoItem.tickDelays);
        ServoItem.multiStack = Arrays.copyOf(ServoItem.multiStack, ConductiveTier.MAX_LEVEL + 1);
        ServoItem.speedBoost = Arrays.copyOf(ServoItem.speedBoost, ConductiveTier.MAX_LEVEL + 1);
        for (ConductiveTier tier : ConductiveTier.values()) {
            int step = tier.level - ConductiveTier.RESONANT;
            ServoItem.range[tier.level] = ServoItem.range[ConductiveTier.RESONANT];
            ServoItem.maxSize[tier.level] = ServoItem.maxSize[ConductiveTier.RESONANT];
            ServoItem.multiStack[tier.level] = ServoItem.multiStack[ConductiveTier.RESONANT];
            ServoItem.tickDelays[tier.level] = 10 - 2 * step;
            ServoItem.speedBoost[tier.level] = (byte) (3 + step);
        }
    }

    private static void configureFluidTransfer() {
        ServoFluid.throttle = Arrays.copyOf(ServoFluid.throttle, ConductiveTier.MAX_LEVEL + 1);
        for (ConductiveTier tier : ConductiveTier.values()) {
            ServoFluid.throttle[tier.level] = 2F + 0.5F * (tier.level - ConductiveTier.RESONANT);
        }
    }

    private static void configureFilters() {
        int resonant = ConductiveTier.RESONANT;
        FilterLogic.maxFilterItems = ConductiveTier.extend(FilterLogic.maxFilterItems);
        FilterLogic.maxFilterItemWidth = ConductiveTier.extend(FilterLogic.maxFilterItemWidth);
        FilterLogic.options = ConductiveTier.extend(FilterLogic.options);
        FilterLogic.minLevels = Arrays.copyOf(FilterLogic.minLevels, ConductiveTier.MAX_LEVEL + 1);
        FilterLogic.maxLevels = Arrays.copyOf(FilterLogic.maxLevels, ConductiveTier.MAX_LEVEL + 1);
        for (ConductiveTier tier : ConductiveTier.values()) {
            int level = tier.level;
            FilterLogic.maxFilterItems[level] = 18;
            FilterLogic.maxFilterItemWidth[level] = 6;
            FilterLogic.options[level] = FilterLogic.options[resonant];
            FilterLogic.minLevels[level] = FilterLogic.minLevels[resonant].clone();
            FilterLogic.maxLevels[level] = FilterLogic.maxLevels[resonant].clone();
            FilterLogic.maxLevels[level][FilterLogic.levelRetainSize] = 320 + 192 * (level - resonant);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void registerRecipes(RegistryEvent.Register<IRecipe> event) {
        for (ConductiveTier tier : ConductiveTier.values()) {
            registerAttachment(ItemServo.servoResonant.getItem(), "dustRedstone", tier);
            registerAttachment(ItemFilter.filterResonant.getItem(), Items.PAPER, tier);
            registerAttachment(ItemRetriever.retrieverResonant.getItem(), Items.ENDER_EYE, tier);
        }
    }

    private static void registerAttachment(Item item, Object component, ConductiveTier tier) {
        String ingot = "ingot" + tier.primary;
        RecipeHelper.addShapedRecipe(new ItemStack(item, 2, tier.level),
                "iGi", "IRI", 'i', "nugget" + tier.secondary, 'G', "blockGlass", 'I', ingot, 'R', component);
        for (int source = 0; source < tier.level; source++) {
            RecipeHelper.addShapelessRecipe(new ItemStack(item, 1, tier.level), new ItemStack(item, 1, source), ingot);
        }
    }
}
