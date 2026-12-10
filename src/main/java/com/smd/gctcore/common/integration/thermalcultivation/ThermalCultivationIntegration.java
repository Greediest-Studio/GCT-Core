package com.smd.gctcore.common.integration.thermalcultivation;

import cofh.core.util.helpers.RecipeHelper;
import cofh.thermalcultivation.init.TCItems;
import cofh.thermalcultivation.item.ItemWateringCan;
import cofh.thermalfoundation.item.ItemFertilizer;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class ThermalCultivationIntegration {
    private ThermalCultivationIntegration() {}

    public static void init() {
        if (!ItemWateringCan.enable) return;
        for (ConductiveTier tier : ConductiveTier.values()) {
            int step = tier.level - ConductiveTier.RESONANT;
            TCItems.itemWateringCan.addEntryItem(tier.level, "standard" + tier.level,
                    tier.scaleCapacity(ItemWateringCan.CAPACITY[ConductiveTier.RESONANT]),
                    80 + 5 * step, 5, EnumRarity.RARE);
        }
        MinecraftForge.EVENT_BUS.register(new ThermalCultivationIntegration());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void registerRecipes(RegistryEvent.Register<IRecipe> event) {
        for (ConductiveTier tier : ConductiveTier.values()) {
            ItemStack output = new ItemStack(TCItems.itemWateringCan, 1, tier.level);
            ItemStack previous = new ItemStack(TCItems.itemWateringCan, 1, tier.level - 1);
            RecipeHelper.addShapedUpgradeRecipe(output, " R ", "IXI", "RYR",
                    'R', ItemFertilizer.fertilizerFlux, 'Y', "nugget" + tier.secondary,
                    'I', "ingot" + tier.primary, 'X', previous);
            RecipeHelper.addColorRecipe(output, output, "dye");
            RecipeHelper.addColorRemoveRecipe(output, output);
        }
    }
}
