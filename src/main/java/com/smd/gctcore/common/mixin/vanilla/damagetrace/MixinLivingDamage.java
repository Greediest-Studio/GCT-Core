package com.smd.gctcore.common.mixin.vanilla.damagetrace;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.smd.gctcore.common.combat.DamageTrace;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityLivingBase.class)
abstract class MixinLivingDamage {
    @Inject(method = "attackEntityFrom", at = @At("HEAD"))
    private void gctcore$difficulty(DamageSource source, float amount, CallbackInfoReturnable<Boolean> ci) {
        DamageTrace trace = DamageTrace.current((EntityLivingBase) (Object) this, source);
        if (trace != null) trace.difficulty(amount);
    }

    @Inject(method = "setHealth", at = @At("HEAD"), cancellable = true)
    private void gctcore$preventDirectHealthLoss(float amount, CallbackInfo ci) {
        EntityLivingBase entity = (EntityLivingBase) (Object) this;
        DamageTrace trace = DamageTrace.current(entity);
        if (trace != null && amount < entity.getHealth()) {
            trace.preventDirect(entity.getHealth() - amount);
            ci.cancel();
        }
    }

    @WrapMethod(method = "applyPotionDamageCalculations")
    private float gctcore$resistance(DamageSource source, float amount, Operation<Float> original) {
        DamageTrace trace = DamageTrace.current((EntityLivingBase) (Object) this, source);
        if (trace == null) return original.call(source, amount);
        trace.beginResistance(amount);
        float result = original.call(source, amount);
        trace.finishResistance(result);
        return result;
    }

    @WrapOperation(method = "applyPotionDamageCalculations", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/util/CombatRules;getDamageAfterMagicAbsorb(FF)F"))
    private float gctcore$protection(float amount, float protection, Operation<Float> original) {
        float result = original.call(amount, protection);
        DamageTrace trace = DamageTrace.current((EntityLivingBase) (Object) this);
        if (trace != null) trace.protection(amount, protection, result);
        return result;
    }

    @WrapOperation(method = "attackEntityFrom", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;setEntityState(Lnet/minecraft/entity/Entity;B)V"))
    private void gctcore$animation(World world, Entity entity, byte state, Operation<Void> original) {
        DamageTrace trace = DamageTrace.current(entity);
        if (trace != null) trace.markAnimation();
        original.call(world, entity, state);
    }

    @WrapOperation(method = "attackEntityFrom", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/item/ItemStack;damageItem(ILnet/minecraft/entity/EntityLivingBase;)V"))
    private void gctcore$helmet(ItemStack stack, int damage, EntityLivingBase wearer, Operation<Void> original) {
        DamageTrace trace = DamageTrace.current(wearer);
        if (trace == null) original.call(stack, damage, wearer);
        else trace.line("helmet");
    }

    @WrapOperation(method = "attackEntityFrom", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/EntityLivingBase;damageShield(F)V"))
    private void gctcore$shield(EntityLivingBase wearer, float damage, Operation<Void> original) {
        DamageTrace trace = DamageTrace.current(wearer);
        if (trace == null) original.call(wearer, damage);
        else trace.amount("shield", damage, 0);
    }

    @WrapOperation(method = "knockBack", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraftforge/common/ForgeHooks;onLivingKnockBack(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/entity/Entity;FDD)Lnet/minecraftforge/event/entity/living/LivingKnockBackEvent;"))
    private LivingKnockBackEvent gctcore$knockback(EntityLivingBase wearer, Entity attacker, float strength,
                                                  double x, double z, Operation<LivingKnockBackEvent> original) {
        LivingKnockBackEvent event = original.call(wearer, attacker, strength, x, z);
        if (DamageTrace.tracesKnockback(wearer, attacker)) event.setCanceled(true);
        return event;
    }
}
