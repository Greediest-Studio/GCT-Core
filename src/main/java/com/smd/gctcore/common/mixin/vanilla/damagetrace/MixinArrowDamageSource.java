package com.smd.gctcore.common.mixin.vanilla.damagetrace;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.smd.gctcore.common.combat.DamageTrace;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityArrow.class)
abstract class MixinArrowDamageSource {
    @WrapOperation(method = "onHit", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z"))
    private boolean gctcore$arrow(Entity target, DamageSource source, float amount, Operation<Boolean> original,
                                 @Local(ordinal = 0) float speed) {
        if (!(target instanceof EntityPlayerMP) || !DamageTrace.isCarried((EntityPlayerMP) target)) {
            return original.call(target, source, amount);
        }
        double power = ((EntityArrow) (Object) this).getDamage();
        int base = MathHelper.ceil(speed * power);
        return DamageTrace.dispatch(target, source, amount, original,
                trace -> trace.line("arrow", DamageTrace.number(speed), DamageTrace.number(power), base,
                        DamageTrace.number(amount - base), DamageTrace.number(amount)));
    }
}
