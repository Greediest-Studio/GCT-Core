package com.smd.gctcore.common.mixin.vanilla.damagetrace;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.smd.gctcore.common.combat.DamageTrace;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.NonNullList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityPlayer.class)
abstract class MixinPlayerDamage {
    @WrapOperation(method = "damageEntity", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraftforge/common/ForgeHooks;onLivingHurt(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/util/DamageSource;F)F"))
    private float gctcore$hurt(EntityLivingBase player, DamageSource source, float amount,
                              Operation<Float> original) {
        DamageTrace trace = DamageTrace.current(player, source);
        if (trace != null) trace.defenseInput(amount);
        float result = original.call(player, source, amount);
        if (trace != null) trace.amount("hurt", amount, result);
        return result;
    }

    @WrapOperation(method = "damageEntity", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraftforge/common/ISpecialArmor$ArmorProperties;applyArmor(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/util/NonNullList;Lnet/minecraft/util/DamageSource;D)F"))
    private float gctcore$armor(EntityLivingBase player, NonNullList<ItemStack> armor, DamageSource source,
                               double amount, Operation<Float> original) {
        DamageTrace trace = DamageTrace.current(player, source);
        float result = original.call(player, armor, source, amount);
        if (trace != null) trace.amount("armor", (float) amount, result);
        return result;
    }

    @WrapOperation(method = "damageEntity", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraftforge/common/ForgeHooks;onLivingDamage(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/util/DamageSource;F)F"))
    private float gctcore$finalDamage(EntityLivingBase player, DamageSource source, float amount,
                                     Operation<Float> original) {
        DamageTrace trace = DamageTrace.current(player, source);
        if (trace != null) trace.absorption(amount);
        float result = original.call(player, source, amount);
        if (trace == null) return result;
        trace.amount("final_event", amount, result);
        return trace.prevent(result);
    }

    @WrapOperation(method = "damageEntity", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/player/EntityPlayer;setAbsorptionAmount(F)V"))
    private void gctcore$preserveAbsorption(EntityPlayer player, float value, Operation<Void> original) {
        DamageTrace trace = DamageTrace.current(player);
        if (trace == null) original.call(player, value);
    }
}
