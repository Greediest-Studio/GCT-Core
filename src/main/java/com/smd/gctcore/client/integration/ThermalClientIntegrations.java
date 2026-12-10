package com.smd.gctcore.client.integration;

import cofh.thermalcultivation.init.TCItems;
import cofh.thermalcultivation.item.ItemWateringCan;
import cofh.thermalexpansion.init.TEItems;
import cofh.thermalfoundation.init.TFItems;
import cofh.thermalinnovation.init.TIItems;
import cofh.thermalinnovation.item.ItemDrill;
import cofh.thermalinnovation.item.ItemInjector;
import cofh.thermalinnovation.item.ItemMagnet;
import cofh.thermalinnovation.item.ItemQuiver;
import cofh.thermalinnovation.item.ItemSaw;
import com.smd.gctcore.client.integration.thermaldynamics.ThermalDynamicsClient;
import com.smd.gctcore.client.integration.thermalexpansion.ThermalExpansionClient;
import com.smd.gctcore.common.integration.ThermalIntegrations;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class ThermalClientIntegrations {
    @SubscribeEvent(priority = EventPriority.LOW)
    public void registerModels(ModelRegistryEvent event) {
        // 热力在自己的 preInit 中已注册模型，这里补上后加入的物品变体。
        if (ThermalIntegrations.enabled("thermalexpansion")) {
            TEItems.itemCapacitor.registerModels();
            TEItems.itemSatchel.registerModels();
            TEItems.itemFrame.registerModels();
            TFItems.itemUpgrade.registerModels();
        }
        if (ThermalIntegrations.enabled("thermaldynamics")) ThermalDynamicsClient.registerModels();
        if (ThermalIntegrations.enabled("thermalcultivation") && ItemWateringCan.enable) {
            TCItems.itemWateringCan.registerModels();
        }
        if (ThermalIntegrations.enabled("thermalinnovation")) {
            if (ItemDrill.enable) TIItems.itemDrill.registerModels();
            if (ItemSaw.enable) TIItems.itemSaw.registerModels();
            if (ItemMagnet.enable) TIItems.itemMagnet.registerModels();
            if (ItemInjector.enable) TIItems.itemInjector.registerModels();
            if (ItemQuiver.enable) TIItems.itemQuiver.registerModels();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void registerTextures(TextureStitchEvent.Pre event) {
        if (ThermalIntegrations.enabled("thermalexpansion")) ThermalExpansionClient.registerTextures(event.getMap());
        if (ThermalIntegrations.enabled("thermaldynamics")) ThermalDynamicsClient.registerTextures(event.getMap());
    }

    public static void init() {
        if (ThermalIntegrations.enabled("thermalexpansion")) ThermalExpansionClient.registerStrongboxTextures();
    }
}
