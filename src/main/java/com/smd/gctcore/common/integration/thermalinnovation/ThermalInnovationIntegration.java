package com.smd.gctcore.common.integration.thermalinnovation;

import cofh.core.util.helpers.RecipeHelper;
import cofh.thermalfoundation.util.TFCrafting;
import cofh.thermalinnovation.init.TIItems;
import cofh.thermalinnovation.item.ItemDrill;
import cofh.thermalinnovation.item.ItemInjector;
import cofh.thermalinnovation.item.ItemMagnet;
import cofh.thermalinnovation.item.ItemQuiver;
import cofh.thermalinnovation.item.ItemSaw;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class ThermalInnovationIntegration {
    private ThermalInnovationIntegration() {}

    public static void init() {
        int resonant = ConductiveTier.RESONANT;
        for (ConductiveTier tier : ConductiveTier.values()) {
            int step = tier.level - resonant;
            String name = "standard" + tier.level;
            if (ItemDrill.enable) {
                TIItems.itemDrill.addEntryItem(tier.level, name, ItemDrill.HARVEST_LEVEL[resonant],
                        ItemDrill.EFFICIENCY[resonant] + 1.5F * step, ItemDrill.ATTACK_DAMAGE[resonant] + 0.5F * step,
                        ItemDrill.ENCHANTABILITY[resonant], tier.scaleCapacity(ItemDrill.CAPACITY[resonant]),
                        tier.scaleCapacity(ItemDrill.XFER[resonant]), FluxToolMiningMode.modeCount(tier), EnumRarity.RARE);
            }
            if (ItemSaw.enable) {
                TIItems.itemSaw.addEntryItem(tier.level, name, ItemSaw.HARVEST_LEVEL[resonant],
                        ItemSaw.EFFICIENCY[resonant] + 1.5F * step, ItemSaw.ATTACK_DAMAGE[resonant] + 0.5F * step,
                        ItemSaw.ENCHANTABILITY[resonant], tier.scaleCapacity(ItemSaw.CAPACITY[resonant]),
                        tier.scaleCapacity(ItemSaw.XFER[resonant]), FluxToolMiningMode.modeCount(tier), EnumRarity.RARE);
            }
            if (ItemMagnet.enable) {
                TIItems.itemMagnet.addEntryItem(tier.level, name, tier.scaleCapacity(ItemMagnet.CAPACITY[resonant]),
                        tier.scaleCapacity(ItemMagnet.XFER[resonant]), tier.level, EnumRarity.RARE);
            }
            if (ItemInjector.enable) {
                TIItems.itemInjector.addEntryItem(tier.level, name,
                        tier.scaleCapacity(ItemInjector.CAPACITY[resonant]), EnumRarity.RARE);
            }
            if (ItemQuiver.enable) {
                TIItems.itemQuiver.addEntryItem(tier.level, name, tier.scaleCapacity(ItemQuiver.CAPACITY_ARROW[resonant]),
                        tier.scaleCapacity(ItemQuiver.CAPACITY_FLUID[resonant]), EnumRarity.RARE);
            }
        }
        MinecraftForge.EVENT_BUS.register(new ThermalInnovationIntegration());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void registerRecipes(RegistryEvent.Register<IRecipe> event) {
        for (ConductiveTier tier : ConductiveTier.values()) {
            if (ItemDrill.enable) registerUpgrade(TIItems.itemDrill, tier, true);
            if (ItemSaw.enable) registerUpgrade(TIItems.itemSaw, tier, true);
            if (ItemMagnet.enable) registerUpgrade(TIItems.itemMagnet, tier, false);
            if (ItemInjector.enable) registerUpgrade(TIItems.itemInjector, tier, false);
            if (ItemQuiver.enable) registerUpgrade(TIItems.itemQuiver, tier, false);
        }
    }

    private static void registerUpgrade(Item item, ConductiveTier tier, boolean diggingTool) {
        ItemStack output = new ItemStack(item, 1, tier.level);
        ItemStack previous = new ItemStack(item, 1, tier.level - 1);
        if (diggingTool) {
            RecipeHelper.addShapedUpgradeRecipe(output, " R ", "IXI", "RGR",
                    'R', "ingot" + tier.secondary, 'G', "block" + tier.primary,
                    'I', "ingot" + tier.primary, 'X', previous);
        } else {
            RecipeHelper.addShapedUpgradeRecipe(output, " R ", "IXI", "R R",
                    'R', "nugget" + tier.secondary, 'I', "ingot" + tier.primary, 'X', previous);
        }
        RecipeHelper.addColorRecipe(output, output, "dye");
        RecipeHelper.addColorRemoveRecipe(output, output);
        if (item == TIItems.itemQuiver) RecipeHelper.addColorRecipe(output, output, "dye", "dye");
        if (item == TIItems.itemInjector || item == TIItems.itemQuiver) {
            TFCrafting.addPotionFillRecipe(output, output, "cofh:potion");
        }
    }
}
