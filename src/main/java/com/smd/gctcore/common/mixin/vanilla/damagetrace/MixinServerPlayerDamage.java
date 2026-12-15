package com.smd.gctcore.common.mixin.vanilla.damagetrace;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.smd.gctcore.common.combat.DamageTrace;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(EntityPlayerMP.class)
abstract class MixinServerPlayerDamage {
    @WrapMethod(method = "attackEntityFrom")
    private boolean gctcore$trace(DamageSource source, float amount, Operation<Boolean> original) {
        return DamageTrace.traceHit((EntityPlayerMP) (Object) this, source, amount, original);
    }
}
