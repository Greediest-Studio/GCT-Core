package com.smd.gctcore.common.mixin.thermalexpansion;

import cofh.core.util.CoreUtils;
import cofh.core.util.helpers.EnergyHelper;
import cofh.redstoneflux.api.IEnergyContainerItem;
import cofh.thermalexpansion.item.ItemCapacitor;
import com.gildedgames.the_aether.api.player.util.IAccessoryInventory;
import com.smd.gctcore.common.integration.aether.AetherAccessoryCharging;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.energy.IEnergyStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemCapacitor.class)
abstract class MixinAetherCapacitorCharging {
    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void gctcore$chargeWornAccessories(ItemStack source, World world, Entity holder, int slot,
                                               boolean selected, CallbackInfo ci) {
        if (!CoreUtils.isFakePlayer(holder)) gctcore$chargeAccessories(source, holder);
    }

    @Inject(method = "onWornTick", at = @At("TAIL"), remap = false)
    private void gctcore$chargeWornAccessories(ItemStack source, EntityLivingBase holder, CallbackInfo ci) {
        gctcore$chargeAccessories(source, holder);
    }

    @Unique
    private void gctcore$chargeAccessories(ItemStack source, Entity holder) {
        ItemCapacitor capacitor = (ItemCapacitor) (Object) this;
        // The two restricted modes are equipment (0) and inventory (1).
        if (!(holder instanceof EntityPlayer) || !capacitor.isActive(source) || capacitor.getMode(source) != 2
                || capacitor.getEnergyStored(source) <= 0) {
            return;
        }
        IAccessoryInventory accessories = AetherAccessoryCharging.getInventory((EntityPlayer) holder);
        if (accessories == null) return;

        boolean changed = false;
        for (ItemStack accessory : accessories.getAccessories()) {
            if (accessory.isEmpty() || accessory == source) continue;
            int limit = Math.min(capacitor.getEnergyStored(source), capacitor.getSend(source));
            if (limit <= 0) break;

            int received = 0;
            if (EnergyHelper.isEnergyContainerItem(accessory)) {
                received = ((IEnergyContainerItem) accessory.getItem()).receiveEnergy(accessory, limit, false);
            } else if (EnergyHelper.isEnergyHandler(accessory)) {
                IEnergyStorage storage = EnergyHelper.getEnergyHandler(accessory);
                if (storage != null) received = storage.receiveEnergy(limit, false);
            }

            if (received > 0) {
                capacitor.extractEnergy(source, received, false);
                changed = true;
            }
        }
        if (changed) accessories.markDirty();
    }
}
