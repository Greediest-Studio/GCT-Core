package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import cofh.thermalexpansion.init.TETextures;
import cofh.thermalexpansion.render.BakeryFrame;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BakeryFrame.class, remap = false)
abstract class MixinFrameBakery {
    @Inject(method = "getFrameTexture", at = @At("HEAD"), cancellable = true, require = 1)
    private void gctcore$conductiveFrame(EnumFacing face, ItemStack stack, CallbackInfoReturnable<TextureAtlasSprite> cir) {
        int level = ConductiveTier.frameLevel(stack.getMetadata());
        if (ConductiveTier.isAdded(level)) cir.setReturnValue(TETextures.CELL_SIDE[level]);
    }

    @Inject(method = "getInnerTexture", at = @At("HEAD"), cancellable = true, require = 1)
    private void gctcore$conductiveInnerFrame(EnumFacing face, ItemStack stack, CallbackInfoReturnable<TextureAtlasSprite> cir) {
        int level = ConductiveTier.frameLevel(stack.getMetadata());
        if (ConductiveTier.isAdded(level)) cir.setReturnValue(TETextures.CELL_INNER[level]);
    }

    @Inject(method = "getCenterTexture", at = @At("HEAD"), cancellable = true, require = 1)
    private void gctcore$conductiveCenter(ItemStack stack, CallbackInfoReturnable<TextureAtlasSprite> cir) {
        int metadata = stack.getMetadata();
        if (metadata >= 144 && ConductiveTier.isAdded(ConductiveTier.frameLevel(metadata))) {
            cir.setReturnValue(TETextures.CELL_CENTER_1);
        }
    }
}
