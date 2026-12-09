package com.smd.gctcore.common.mixin.hooked;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.smd.gctcore.common.integration.hooked.VoidHookIntegration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "thecodewarrior.hooked.common.HookTickHandler", remap = false)
public abstract class MixinHookTrail {
    @WrapOperation(method = "entityTick", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnParticle(Lnet/minecraft/util/EnumParticleTypes;ZDDDDDD[I)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/world/World;func_175682_a(Lnet/minecraft/util/EnumParticleTypes;ZDDDDDD[I)V")
    }, require = 1)
    private void gctcore$spawnBlackTrail(World world, EnumParticleTypes type, boolean longDistance,
            double x, double y, double z, double vx, double vy, double vz, int[] parameters,
            Operation<Void> original, LivingEvent.LivingUpdateEvent event) {
        if (type == EnumParticleTypes.PORTAL && event.getEntityLiving() instanceof EntityPlayer
                && VoidHookIntegration.isVoidHookActive((EntityPlayer) event.getEntityLiving())) {
            Particle particle = Minecraft.getMinecraft().effectRenderer.spawnEffectParticle(
                    EnumParticleTypes.SMOKE_NORMAL.getParticleID(), x, y, z,
                    vx * 0.025D, vy * 0.025D, vz * 0.025D);
            if (particle != null) particle.setRBGColorF(0.025F, 0.025F, 0.025F);
            return;
        }
        original.call(world, type, longDistance, x, y, z, vx, vy, vz, parameters);
    }
}
