package com.smd.gctcore.common.mixin.lycanitesmobs;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.lycanitesmobs.ExtendedWorld;
import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import com.lycanitesmobs.core.spawner.MobSpawn;
import com.lycanitesmobs.core.spawner.Spawner;
import com.smd.gctcore.common.integration.lycanitesmobs.CreatureSpawnAttributes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = Spawner.class, remap = false)
abstract class MixinSpawner {
    @WrapOperation(method = "spawnEntity", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/World;spawnEntity(Lnet/minecraft/entity/Entity;)Z"), require = 1)
    private boolean gctcore$prepareBeforeJoin(World world, Entity entity, Operation<Boolean> spawn,
            World spawnWorld, ExtendedWorld extendedWorld, EntityLiving living, int level, MobSpawn definition,
            EntityPlayer player, int chainDepth) {
        if (!world.isRemote && entity instanceof BaseCreatureEntity) {
            ((CreatureSpawnAttributes.SpawnDefinition) definition).gctcore$prepareCreature((BaseCreatureEntity) entity);
        }
        return spawn.call(world, entity);
    }
}
