package com.smd.gctcore.common.mixin.dungeonadditions;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.dungeon_additions.da.entity.dark_dungeon.EntityDarkAssassin", remap = false)
abstract class MixinEntityDarkAssassin {
    @ModifyExpressionValue(
            method = "startAttack(Lnet/minecraft/entity/EntityLivingBase;FZ)I",
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;sqrt(D)D"),
            require = 1
    )
    private double gctcore$useFiniteAttackDistance(double distance) {
        // All eligible close-range attacks share the same inverse-distance weight.
        return distance > 0.0D && Double.isFinite(distance) ? distance : 1.0D;
    }
}
