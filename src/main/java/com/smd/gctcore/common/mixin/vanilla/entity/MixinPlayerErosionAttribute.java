package com.smd.gctcore.common.mixin.vanilla.entity;

import com.smd.gctcore.api.NilfheimErosion;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayer.class)
public abstract class MixinPlayerErosionAttribute {
    @Inject(method = "applyEntityAttributes", at = @At("RETURN"))
    private void gctcore$registerErosionResistance(CallbackInfo ci) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        player.getAttributeMap().registerAttribute(NilfheimErosion.EROSION_RESISTANCE);
    }
}
