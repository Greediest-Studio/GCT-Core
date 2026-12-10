package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import cofh.thermalexpansion.item.ItemSatchel;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemSatchel.class, remap = false)
abstract class MixinSatchelFilter {
    @Inject(method = "getFilterSize", at = @At("HEAD"), cancellable = true, require = 1)
    private static void gctcore$conductiveFilterSize(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (ConductiveTier.isAdded(ItemSatchel.getLevel(stack))) cir.setReturnValue(15);
    }
}
