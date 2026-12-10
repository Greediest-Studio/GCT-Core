package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import cofh.thermalexpansion.init.TETextures;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

@Mixin(value = TETextures.class, remap = false)
abstract class MixinConductiveTextures {
    @Inject(method = "registerTextures", at = @At("RETURN"), require = 1)
    private static void gctcore$registerConductiveSprites(TextureMap map, CallbackInfo ci) {
        TETextures.MACHINE_OVERLAY = gctcore$add(map, TETextures.MACHINE_OVERLAY, "blocks/machine/machine_overlay_");
        TETextures.DYNAMO_OVERLAY = gctcore$add(map, TETextures.DYNAMO_OVERLAY, "blocks/dynamo/dynamo_overlay_");
        TETextures.CACHE_TOP = gctcore$add(map, TETextures.CACHE_TOP, "blocks/storage/cache_top_");
        TETextures.CACHE_BOTTOM = gctcore$add(map, TETextures.CACHE_BOTTOM, "blocks/storage/cache_bottom_");
        TETextures.CACHE_SIDE = gctcore$add(map, TETextures.CACHE_SIDE, "blocks/storage/cache_side_");
        TETextures.CACHE_FACE = gctcore$add(map, TETextures.CACHE_FACE, "blocks/storage/cache_face_");
        TETextures.STRONGBOX_TOP = gctcore$add(map, TETextures.STRONGBOX_TOP, "blocks/storage/strongbox_top_");
        TETextures.CELL_SIDE = gctcore$add(map, TETextures.CELL_SIDE, "blocks/storage/cell_side_");
        TETextures.CELL_INNER = gctcore$add(map, TETextures.CELL_INNER, "blocks/storage/cell_inner_");
        TETextures.TANK_TOP = gctcore$add(map, TETextures.TANK_TOP, "blocks/storage/tank_top_");
        for (int mode = 0; mode < 2; mode++) {
            TETextures.TANK_SIDE[mode] = gctcore$add(map, TETextures.TANK_SIDE[mode], "blocks/storage/tank_side_" + mode + "_");
            TETextures.TANK_BOTTOM[mode] = gctcore$add(map, TETextures.TANK_BOTTOM[mode], "blocks/storage/tank_bottom_" + mode + "_");
        }
        TETextures.RESERVOIR = gctcore$add(map, TETextures.RESERVOIR, "items/reservoir/reservoir_");
    }

    private static TextureAtlasSprite[] gctcore$add(TextureMap map, TextureAtlasSprite[] tiers, String path) {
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
