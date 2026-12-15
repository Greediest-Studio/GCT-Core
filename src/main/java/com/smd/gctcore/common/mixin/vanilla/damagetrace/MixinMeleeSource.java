package com.smd.gctcore.common.mixin.vanilla.damagetrace;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.smd.gctcore.common.combat.DamageTrace;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityMob.class)
abstract class MixinMeleeSource {
    @WrapOperation(method = "attackEntityAsMob", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z"))
    private boolean gctcore$mob(Entity target, DamageSource source, float amount, Operation<Boolean> original) {
        if (!(target instanceof EntityPlayerMP) || !DamageTrace.isCarried((EntityPlayerMP) target)) {
            return original.call(target, source, amount);
        }
        EntityMob mob = (EntityMob) (Object) this;
        return DamageTrace.dispatch(target, source, amount, original, trace -> {
            trace.attackAttribute(mob);
            trace.line("melee_output", DamageTrace.number(amount));
        });
    }
}
