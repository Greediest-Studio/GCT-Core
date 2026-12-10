package com.smd.gctcore.client.integration.thermaldynamics;

import cofh.thermaldynamics.init.TDItems;
import cofh.thermaldynamics.init.TDTextures;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import java.util.Arrays;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.ModelLoader;

public final class ThermalDynamicsClient {
    private ThermalDynamicsClient() {}

    public static void registerTextures(TextureMap map) {
        for (int state = 0; state < TDTextures.SERVO_BASE.length; state++) {
            TDTextures.SERVO_BASE[state] = extendSprites(map, TDTextures.SERVO_BASE[state], "servo/servo_base_" + state + "_");
            TDTextures.RETRIEVER_BASE[state] = extendSprites(map, TDTextures.RETRIEVER_BASE[state], "retriever/retriever_base_" + state + "_");
        }
        TDTextures.FILTER_BASE = extendSprites(map, TDTextures.FILTER_BASE, "filter/filter_");
    }

    public static void registerModels() {
        registerModels(TDItems.itemServo);
        registerModels(TDItems.itemFilter);
        registerModels(TDItems.itemRetriever);
    }

    private static void registerModels(Item item) {
        for (ConductiveTier tier : ConductiveTier.values()) {
            String model = "gctcore:thermaldynamics/" + item.getRegistryName().getPath() + "_" + tier.level;
            ModelLoader.setCustomModelResourceLocation(item, tier.level, new ModelResourceLocation(model, "inventory"));
        }
    }

    private static TextureAtlasSprite[] extendSprites(TextureMap map, TextureAtlasSprite[] original, String path) {
        TextureAtlasSprite[] sprites = Arrays.copyOf(original, ConductiveTier.MAX_LEVEL + 1);
        for (ConductiveTier tier : ConductiveTier.values()) {
            sprites[tier.level] = map.registerSprite(new ResourceLocation("gctcore",
                    "blocks/duct/attachment/" + path + tier.level));
        }
        return sprites;
    }
}
