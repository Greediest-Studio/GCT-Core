package com.smd.gctcore.common.mixin.vanilla.damagetrace;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.smd.gctcore.common.combat.DamageTrace;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityPlayer.class)
abstract class MixinPlayerDamageSource {
    @WrapMethod(method = "attackTargetEntityWithCurrentItem")
    private void gctcore$traceAttackListeners(Entity target, Operation<Void> original) {
        DamageTrace.tracePlayerAttack((EntityPlayer) (Object) this, target, original);
    }

    @WrapOperation(method = "attackTargetEntityWithCurrentItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z"))
    private boolean gctcore$melee(Entity target, DamageSource source, float amount, Operation<Boolean> original,
                                 @Local(ordinal = 1) float enchantment, @Local(ordinal = 2) float cooldown,
                                 @Share("critical") LocalRef<Float> critical) {
        if (!(target instanceof EntityPlayerMP) || !DamageTrace.isCarried((EntityPlayerMP) target)) {
            return original.call(target, source, amount);
        }
        EntityPlayer attacker = (EntityPlayer) (Object) this;
        Float applied = critical.get();
        float multiplier = applied == null ? 1 : applied;
        return DamageTrace.dispatch(target, source, amount, original, trace -> {
            trace.attackAttribute(attacker);
            trace.line("cooldown", DamageTrace.number(cooldown),
                    DamageTrace.number(0.2F + cooldown * cooldown * 0.8F));
            trace.line("melee", DamageTrace.number(multiplier), DamageTrace.number(amount - enchantment),
                    DamageTrace.number(enchantment),
                    DamageTrace.number(amount));
        });
    }

    @WrapOperation(method = "attackTargetEntityWithCurrentItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/event/entity/player/CriticalHitEvent;getDamageModifier()F", remap = false))
    private float gctcore$critical(CriticalHitEvent hit, Operation<Float> original,
                                   @Share("critical") LocalRef<Float> critical) {
        float modifier = original.call(hit);
        critical.set(modifier);
        return modifier;
    }

    @WrapOperation(method = "attackTargetEntityWithCurrentItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/EntityLivingBase;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z"))
    private boolean gctcore$sweep(EntityLivingBase target, DamageSource source, float amount, Operation<Boolean> original,
                                 @Local(ordinal = 0) float primary) {
        if (!(target instanceof EntityPlayerMP) || !DamageTrace.isCarried((EntityPlayerMP) target)) {
            return original.call(target, source, amount);
        }
        return DamageTrace.dispatch(target, source, amount, original, trace -> {
            trace.attackAttribute((EntityPlayer) (Object) this);
            trace.line("sweep", DamageTrace.number(primary), DamageTrace.number(amount));
        });
    }
}
