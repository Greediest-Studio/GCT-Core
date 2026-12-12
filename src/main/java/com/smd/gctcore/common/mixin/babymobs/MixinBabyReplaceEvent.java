package com.smd.gctcore.common.mixin.babymobs;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Pseudo
@Mixin(targets = "furgl.babyMobs.common.event.BabyReplaceEvent", remap = false)
public abstract class MixinBabyReplaceEvent {
    @Unique
    private static final String SPAWN_ENTITY =
            "spawnEntity(Ljava/lang/Class;Lnet/minecraft/entity/Entity;Lnet/minecraft/entity/Entity;)Lnet/minecraft/entity/Entity;";

    @Shadow
    private Entity spawnEntity(Class<?> type, Entity original, Entity riderToIgnore) {
        throw new AssertionError();
    }

    @ModifyArg(method = SPAWN_ENTITY, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/entity/Entity;readFromNBT(Lnet/minecraft/nbt/NBTTagCompound;)V"), require = 1)
    private NBTTagCompound gctcore$stripPassengers(NBTTagCompound nbt) {
        nbt.removeTag("Passengers");
        return nbt;
    }

    @WrapOperation(method = SPAWN_ENTITY, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/entity/Entity;isBeingRidden()Z"), require = 1)
    private boolean gctcore$replacePassengers(Entity original, Operation<Boolean> isBeingRidden,
                                              @Local(argsOnly = true, ordinal = 1) Entity riderToIgnore,
                                              @Local(ordinal = 2) Entity replacement) {
        if (isBeingRidden.call(original)) {
            for (Entity passenger : original.getPassengers()) {
                if (passenger != riderToIgnore) {
                    spawnEntity(passenger.getClass(), passenger, original).startRiding(replacement);
                    passenger.setDead();
                }
            }
        }
        // 直接乘客已逐个重建，跳过原版只处理一个递归乘客的分支。
        return false;
    }
}
