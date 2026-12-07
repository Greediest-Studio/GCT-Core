package com.smd.gctcore.common.mixin.ToroHUD;

import io.netty.buffer.ByteBuf;
import net.minecraft.potion.PotionEffect;
import net.torocraft.torohud.network.MessageEntityStatsResponse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Collection;

@Mixin(value = MessageEntityStatsResponse.class, remap = false)
public abstract class MixinMessageEntityStatsResponse {

    @Shadow
    private Collection<PotionEffect> potions;

    @Inject(method = "<init>(ILjava/util/Collection;)V", at = @At("RETURN"))
    private void gctcore$copyValidPotions(int id, Collection<PotionEffect> potions, CallbackInfo ci) {
        if (potions == null || potions.isEmpty()) {
            this.potions = new ArrayList<>();
            return;
        }
        ArrayList<PotionEffect> valid = new ArrayList<>(potions.size());
        for (PotionEffect effect : potions) {
            if (effect != null && effect.getPotion() != null) {
                valid.add(effect);
            }
        }
        this.potions = valid;
    }

    @Inject(method = "readPotions", at = @At("RETURN"))
    private void gctcore$filterReadPotions(ByteBuf buf, CallbackInfo ci) {
        if (this.potions != null) {
            this.potions.removeIf(effect -> effect == null || effect.getPotion() == null);
        }
    }
}
