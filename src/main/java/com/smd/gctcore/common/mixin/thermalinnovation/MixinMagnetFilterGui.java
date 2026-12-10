package com.smd.gctcore.common.mixin.thermalinnovation;

import cofh.thermalinnovation.gui.client.GuiMagnetFilter;
import cofh.thermalinnovation.item.ItemMagnet;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = GuiMagnetFilter.class, remap = false)
abstract class MixinMagnetFilterGui {
    @Redirect(method = "<init>", at = @At(value = "INVOKE", ordinal = 1,
            target = "Lcofh/thermalinnovation/item/ItemMagnet;getLevel(Lnet/minecraft/item/ItemStack;)I"), require = 1)
    private int gctcore$filterTextureIndex(ItemStack stack) {
        return Math.min(ConductiveTier.RESONANT, ItemMagnet.getLevel(stack));
    }
}
