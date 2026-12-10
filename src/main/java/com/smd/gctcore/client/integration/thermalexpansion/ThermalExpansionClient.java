package com.smd.gctcore.client.integration.thermalexpansion;

import cofh.thermalexpansion.init.TETextures;
import cofh.thermalexpansion.render.RenderStrongbox;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import java.util.Arrays;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;

public final class ThermalExpansionClient {
    private ThermalExpansionClient() {}

    public static void registerTextures(TextureMap map) {
        TETextures.MACHINE_OVERLAY = extendSprites(map, TETextures.MACHINE_OVERLAY, "blocks/machine/machine_overlay_");
        TETextures.DYNAMO_OVERLAY = extendSprites(map, TETextures.DYNAMO_OVERLAY, "blocks/dynamo/dynamo_overlay_");
        TETextures.CACHE_TOP = extendSprites(map, TETextures.CACHE_TOP, "blocks/storage/cache_top_");
        TETextures.CACHE_BOTTOM = extendSprites(map, TETextures.CACHE_BOTTOM, "blocks/storage/cache_bottom_");
        TETextures.CACHE_SIDE = extendSprites(map, TETextures.CACHE_SIDE, "blocks/storage/cache_side_");
        TETextures.CACHE_FACE = extendSprites(map, TETextures.CACHE_FACE, "blocks/storage/cache_face_");
        TETextures.STRONGBOX_TOP = extendSprites(map, TETextures.STRONGBOX_TOP, "blocks/storage/strongbox_top_");
        TETextures.CELL_SIDE = extendSprites(map, TETextures.CELL_SIDE, "blocks/storage/cell_side_");
        TETextures.CELL_INNER = extendSprites(map, TETextures.CELL_INNER, "blocks/storage/cell_inner_");
        TETextures.TANK_TOP = extendSprites(map, TETextures.TANK_TOP, "blocks/storage/tank_top_");
        for (int mode = 0; mode < 2; mode++) {
            TETextures.TANK_SIDE[mode] = extendSprites(map, TETextures.TANK_SIDE[mode], "blocks/storage/tank_side_" + mode + "_");
            TETextures.TANK_BOTTOM[mode] = extendSprites(map, TETextures.TANK_BOTTOM[mode], "blocks/storage/tank_bottom_" + mode + "_");
        }
        TETextures.RESERVOIR = extendSprites(map, TETextures.RESERVOIR, "items/reservoir/reservoir_");
    }

    public static void registerStrongboxTextures() {
        ResourceLocation creative = RenderStrongbox.TEXTURES[ConductiveTier.FIRST_LEVEL];
        RenderStrongbox.TEXTURES = Arrays.copyOf(RenderStrongbox.TEXTURES, ConductiveTier.MAX_LEVEL + 2);
        RenderStrongbox.TEXTURES[ConductiveTier.MAX_LEVEL + 1] = creative;
        for (ConductiveTier tier : ConductiveTier.values()) {
            RenderStrongbox.TEXTURES[tier.level] = new ResourceLocation("gctcore",
                    "textures/blocks/storage/strongbox_" + tier.level + ".png");
        }
    }

    private static TextureAtlasSprite[] extendSprites(TextureMap map, TextureAtlasSprite[] tiers, String path) {
        int count = ConductiveTier.MAX_LEVEL - ConductiveTier.FIRST_LEVEL + 1;
        TextureAtlasSprite[] extended = Arrays.copyOf(tiers, tiers.length + count);
        if (tiers.length > ConductiveTier.FIRST_LEVEL) {
            extended[ConductiveTier.MAX_LEVEL + 1] = tiers[ConductiveTier.FIRST_LEVEL];
        }
        for (ConductiveTier tier : ConductiveTier.values()) {
            extended[tier.level] = map.registerSprite(new ResourceLocation("gctcore", path + tier.level));
        }
        return extended;
    }
}
