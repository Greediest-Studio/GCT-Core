package com.smd.gctcore.common.mixin.draconicevolution;

import com.brandon3055.brandonscore.utils.ItemNBTHelper;
import com.brandon3055.draconicevolution.items.tools.DraconiumCapacitor;
import com.gildedgames.the_aether.api.player.util.IAccessoryInventory;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.smd.gctcore.common.integration.aether.AetherAccessoryCharging;
import com.smd.gctcore.common.items.draconicevolution.ChaoticFluxCapacitor;
import com.smd.gctcore.common.items.draconicevolution.FrostburnFluxCapacitor;
import com.smd.gctcore.common.items.draconicevolution.OrderedFluxCapacitor;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = {DraconiumCapacitor.class, ChaoticFluxCapacitor.class, OrderedFluxCapacitor.class,
        FrostburnFluxCapacitor.class}, remap = false)
abstract class MixinAetherCapacitorCharging {
    @Inject(method = "updateEnergy", at = @At("HEAD"))
    private void gctcore$addAetherAccessories(ItemStack source, EntityPlayer player, List<ItemStack> targets, CallbackInfo ci,
                                              @Share("aetherInventory") LocalRef<IAccessoryInventory> inventory) {
        if (ItemNBTHelper.getShort(source, "Mode", (short) 0) != 4) return;
        IAccessoryInventory accessories = AetherAccessoryCharging.getInventory(player);
        if (accessories == null) return;

        for (ItemStack accessory : accessories.getAccessories()) {
            if (!accessory.isEmpty() && accessory != source && !targets.contains(accessory)) {
                targets.add(accessory);
                inventory.set(accessories);
            }
        }
    }

    @WrapOperation(method = "updateEnergy", at = @At(value = "INVOKE",
            target = "Lcom/brandon3055/brandonscore/lib/EnergyHelper;insertEnergy(Lnet/minecraft/item/ItemStack;IZ)I"))
    private int gctcore$trackAccessoryCharge(ItemStack target, int amount, boolean simulate, Operation<Integer> original,
                                            @Share("aetherInventory") LocalRef<IAccessoryInventory> inventory,
                                            @Share("aetherChanged") LocalBooleanRef changed) {
        int received = original.call(target, amount, simulate);
        IAccessoryInventory accessories = inventory.get();
        if (!simulate && received > 0 && accessories != null && accessories.getAccessories().contains(target)) {
            changed.set(true);
        }
        return received;
    }

    @Inject(method = "updateEnergy", at = @At("TAIL"))
    private void gctcore$syncAccessories(ItemStack source, EntityPlayer player, List<ItemStack> targets, CallbackInfo ci,
                                        @Share("aetherInventory") LocalRef<IAccessoryInventory> inventory,
                                        @Share("aetherChanged") LocalBooleanRef changed) {
        if (changed.get()) inventory.get().markDirty();
    }
}
