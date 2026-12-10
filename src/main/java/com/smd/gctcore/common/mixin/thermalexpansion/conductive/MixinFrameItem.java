package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import cofh.core.item.ItemMulti;
import cofh.thermalexpansion.item.ItemFrame;
import net.minecraft.item.EnumRarity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemFrame.class, remap = false)
abstract class MixinFrameItem {
    @Inject(method = "preInit", at = @At("RETURN"), require = 1)
    private void gctcore$registerConductive(CallbackInfoReturnable<Boolean> cir) {
        ItemMulti item = (ItemMulti) (Object) this;
        for (ConductiveTier tier : ConductiveTier.values()) {
            item.addItem(ConductiveTier.frame(tier.level, false), "frameCell" + tier.level, EnumRarity.RARE);
            item.addItem(ConductiveTier.frame(tier.level, true), "frameCell" + tier.level + "Filled", EnumRarity.RARE);
        }
    }
}
