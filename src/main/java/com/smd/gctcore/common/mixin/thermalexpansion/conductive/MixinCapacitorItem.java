package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import cofh.thermalexpansion.item.ItemCapacitor;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemCapacitor.class, remap = false)
abstract class MixinCapacitorItem {
    @Invoker(value = "addEntryItem", remap = false)
    abstract ItemStack gctcore$addEntry(int meta, String name, int send, int recv, int capacity, EnumRarity rarity);

    @Inject(method = "preInit", at = @At("RETURN"), require = 1)
    private void gctcore$registerConductive(CallbackInfoReturnable<Boolean> cir) {
        for (ConductiveTier tier : ConductiveTier.values()) {
            gctcore$addEntry(tier.level, "standard" + tier.level,
                    tier.scaleCapacity(ItemCapacitor.SEND[ConductiveTier.RESONANT]),
                    tier.scaleCapacity(ItemCapacitor.RECV[ConductiveTier.RESONANT]),
                    tier.scaleCapacity(ItemCapacitor.CAPACITY[ConductiveTier.RESONANT]), EnumRarity.RARE);
        }
    }
}
