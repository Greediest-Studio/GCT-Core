package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import cofh.thermalexpansion.render.RenderStrongbox;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

@Mixin(value = RenderStrongbox.class, remap = false)
abstract class MixinStrongboxRenderer {
    @Shadow(remap = false) @Final @Mutable private static ResourceLocation[] TEXTURES;

    @Inject(method = "initialize", at = @At("RETURN"), require = 1)
    private static void gctcore$registerStrongboxTextures(CallbackInfo ci) {
        ResourceLocation creative = TEXTURES[ConductiveTier.FIRST_LEVEL];
        TEXTURES = Arrays.copyOf(TEXTURES, ConductiveTier.MAX_LEVEL + 2);
        TEXTURES[ConductiveTier.MAX_LEVEL + 1] = creative;
        for (ConductiveTier tier : ConductiveTier.values()) {
            TEXTURES[tier.level] = new ResourceLocation("gctcore",
                    "textures/blocks/storage/strongbox_" + tier.level + ".png");
        }
    }

    @ModifyConstant(method = {"render(Lcofh/thermalexpansion/block/storage/TileStrongbox;DDDFIF)V", "renderItem"},
            constant = @Constant(intValue = 5), require = 2)
    private int gctcore$creativeStrongboxIndex(int index) {
        return ConductiveTier.MAX_LEVEL + 1;
    }
}
