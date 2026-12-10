package com.smd.gctcore.common.mixin.enderio;

import crazypants.enderio.base.config.config.PersonalConfig;
import crazypants.enderio.base.gui.tooltip.TooltipHandlerBurnTime;
import crazypants.enderio.base.machine.fuel.ISolidFuelHandler;
import crazypants.enderio.base.machine.fuel.SolidFuelCenter;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Avoids invoking {@code SolidFuelCenter.getActiveSolidFuelHandler().getBurnTime(stack)} (which fires
 * {@code FurnaceFuelBurnTimeEvent}) when the player is not inside a generator GUI and furnace fuel
 * tooltips are disabled in {@code PersonalConfig}.
 */
@Mixin(value = TooltipHandlerBurnTime.class, remap = false)
public abstract class MixinTooltipHandlerBurnTime {

    @Inject(method = "addCommonEntries(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/player/EntityPlayer;Ljava/util/List;Z)V",
            at = @At("HEAD"), cancellable = true)
    private void gctcore$skipBurnTimeWhenDisabled(ItemStack itemstack, EntityPlayer entityplayer, List<String> list, boolean flag, CallbackInfo ci) {
        ISolidFuelHandler handler = SolidFuelCenter.getActiveSolidFuelHandler();
        if (!handler.isInGUI() && !PersonalConfig.tooltipsAddFurnaceFuel.get()) {
            ci.cancel();
        }
    }
}
