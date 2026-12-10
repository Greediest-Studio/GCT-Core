package com.smd.gctcore.common.mixin.thermalinnovation;

import cofh.thermalinnovation.item.ItemMagnet;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = ItemMagnet.class, remap = false)
abstract class MixinMagnetTier {
    @Redirect(method = "getFilterSize", at = @At(value = "INVOKE",
            target = "Lcofh/thermalinnovation/item/ItemMagnet;getLevel(Lnet/minecraft/item/ItemStack;)I"), require = 1)
    private static int gctcore$filterSizeIndex(ItemStack stack) {
        return Math.min(ConductiveTier.RESONANT, ItemMagnet.getLevel(stack));
    }

}
