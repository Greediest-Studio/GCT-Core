package com.smd.gctcore.common.mixin.mousetweaks;

import com.llamalad7.mixinextras.sugar.Local;
import com.smd.gctcore.client.InventoryTooltipScroll;
import net.minecraft.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Pseudo
@Mixin(targets = "yalter.mousetweaks.Main", remap = false)
abstract class MixinMouseTweaksMain {

    @ModifyArg(
            method = "handleWheel(Lnet/minecraft/inventory/Slot;)V",
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;abs(I)I", ordinal = 0),
            index = 0,
            require = 0
    )
    private static int gctcore$suppressWheelWhileScrollingTooltip(int wheel,
                                                                  @Local(argsOnly = true) Slot selectedSlot) {
        return wheel != 0 && InventoryTooltipScroll.shouldSuppressMouseTweaksWheel(selectedSlot) ? 0 : wheel;
    }
}
