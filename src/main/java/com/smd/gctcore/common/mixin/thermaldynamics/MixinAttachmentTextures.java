package com.smd.gctcore.common.mixin.thermaldynamics;

import cofh.thermaldynamics.init.TDTextures;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

@Mixin(value = TDTextures.class, remap = false)
abstract class MixinAttachmentTextures {
    @Inject(method = "registerTextures", at = @At("RETURN"), require = 1)
    private static void gctcore$registerTierTextures(TextureMap map, CallbackInfo ci) {
        for (int state = 0; state < TDTextures.SERVO_BASE.length; state++) {
            TDTextures.SERVO_BASE[state] = gctcore$extendSprites(map, TDTextures.SERVO_BASE[state], "servo/servo_base_" + state + "_");
            TDTextures.RETRIEVER_BASE[state] = gctcore$extendSprites(map, TDTextures.RETRIEVER_BASE[state], "retriever/retriever_base_" + state + "_");
        }
        TDTextures.FILTER_BASE = gctcore$extendSprites(map, TDTextures.FILTER_BASE, "filter/filter_");
    }

    @Unique
    private static TextureAtlasSprite[] gctcore$extendSprites(TextureMap map, TextureAtlasSprite[] original, String path) {
        TextureAtlasSprite[] sprites = Arrays.copyOf(original, ConductiveTier.MAX_LEVEL + 1);
        for (ConductiveTier tier : ConductiveTier.values()) {
            sprites[tier.level] = map.registerSprite(new ResourceLocation("gctcore",
                    "blocks/duct/attachment/" + path + tier.level));
        }
        return sprites;
    }
}
