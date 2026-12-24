package com.smd.gctcore.common.mixin.vanilla.world;

import com.smd.gctcore.common.integration.lycanitesmobs.CreatureSpawnAttributes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldEntitySpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Group;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Prevents {@link WorldEntitySpawner#canCreatureTypeSpawnAtLocation} from synchronously loading
 * unloaded edge chunks when spawn pack offsets step past the loaded chunk radius.
 */
@Mixin(WorldEntitySpawner.class)
public abstract class MixinWorldEntitySpawner {

    @Group(name = "gctcore$naturalSpawn", min = 1)
    @ModifyArg(method = "findChunksForSpawning", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/WorldServer;spawnEntity(Lnet/minecraft/entity/Entity;)Z"), index = 0, require = 0)
    private Entity gctcore$prepareNaturalSpawn(Entity entity) {
        return gctcore$prepareLycanitesAttributes(entity);
    }

    // FFD replaces the vanilla calls with static spawn hooks before Mixin runs.
    @Group(name = "gctcore$naturalSpawn", min = 1)
    @ModifyArg(method = "findChunksForSpawning", at = @At(value = "INVOKE", remap = false, target =
            "Lxy177/farmersfuturedelight/common/entity/WaterSpawnLimits;spawn(Lnet/minecraft/world/WorldServer;"
                    + "Lnet/minecraft/entity/Entity;Lxy177/farmersfuturedelight/common/entity/WaterSpawnLimits;)Z"),
            index = 1, require = 0)
    private Entity gctcore$prepareFfdNaturalSpawn(Entity entity) {
        return gctcore$prepareLycanitesAttributes(entity);
    }

    @Group(name = "gctcore$worldGenSpawn", min = 1)
    @ModifyArg(method = "performWorldGenSpawning", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;spawnEntity(Lnet/minecraft/entity/Entity;)Z"), index = 0, require = 0)
    private static Entity gctcore$prepareWorldGenSpawn(Entity entity) {
        return gctcore$prepareLycanitesAttributes(entity);
    }

    @Group(name = "gctcore$worldGenSpawn", min = 1)
    @ModifyArg(method = "performWorldGenSpawning", at = @At(value = "INVOKE", remap = false, target =
            "Lxy177/farmersfuturedelight/common/entity/FFDSpringAnimals;spawnBeforeInitialization("
                    + "Lnet/minecraft/world/World;Lnet/minecraft/entity/Entity;)Z"), index = 1, require = 0)
    private static Entity gctcore$prepareFfdWorldGenSpawn(Entity entity) {
        return gctcore$prepareLycanitesAttributes(entity);
    }

    @Unique
    private static Entity gctcore$prepareLycanitesAttributes(Entity entity) {
        if (entity instanceof CreatureSpawnAttributes) {
            ((CreatureSpawnAttributes) entity).gctcore$prepareNaturalSpawnAttributes();
        }
        return entity;
    }

    @Inject(method = "canCreatureTypeSpawnAtLocation", at = @At("HEAD"), cancellable = true)
    private static void gctcore$skipUnloadedChunkSpawnCheck(
            EntityLiving.SpawnPlacementType spawnPlacementTypeIn,
            World worldIn,
            BlockPos pos,
            CallbackInfoReturnable<Boolean> cir) {
        if (worldIn != null && pos != null && !worldIn.isBlockLoaded(pos)) {
            cir.setReturnValue(false);
        }
    }
}
