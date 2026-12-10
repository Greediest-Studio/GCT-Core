package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import cofh.thermalexpansion.gui.client.storage.GuiSatchelFilter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = GuiSatchelFilter.class, remap = false)
abstract class MixinSatchelFilterGui {
    @Redirect(method = "<init>", at = @At(value = "INVOKE",
            target = "Lcofh/thermalexpansion/item/ItemSatchel;getLevel(Lnet/minecraft/item/ItemStack;)I"), require = 1)
    private int gctcore$filterTextureIndex(net.minecraft.item.ItemStack stack) {
        return Math.min(4, cofh.thermalexpansion.item.ItemSatchel.getLevel(stack));
    }
}
