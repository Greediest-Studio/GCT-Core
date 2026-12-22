package com.smd.gctcore.common.mixin.farmersfuturedelight;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.smd.gctcore.common.integration.farmersfuturedelight.RaidSpawnContext;
import com.smd.gctcore.common.integration.farmersfuturedelight.RaidSpawnPlacement;
import net.minecraft.entity.EntityLiving;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.fml.common.eventhandler.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Pseudo
@Mixin(targets = "xy177.farmersfuturedelight.common.raid.RaidWaveSpawner", remap = false)
abstract class MixinRaidWaveSpawner {
    // 两参数的 findPosition 仅转发调用，地面检查位于三参数重载中。
    @WrapOperation(method = {
            "findPosition(Lxy177/farmersfuturedelight/common/raid/RaidInstance;II)Lnet/minecraft/util/math/BlockPos;",
            "validVillagePosition", "validCustomGround"
    }, at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/world/WorldEntitySpawner;func_180267_a(Lnet/minecraft/entity/EntityLiving$SpawnPlacementType;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)Z"),
            @At(value = "INVOKE", target = "Lnet/minecraft/world/WorldEntitySpawner;canCreatureTypeSpawnAtLocation(Lnet/minecraft/entity/EntityLiving$SpawnPlacementType;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)Z")
    }, require = 2)
    private static boolean gctcore$allowAnyGround(EntityLiving.SpawnPlacementType type, World world,
                                                   BlockPos position, Operation<Boolean> original) {
        return !world.isOutsideBuildHeight(position);
    }

    @Inject(method = "findPosition(Lxy177/farmersfuturedelight/common/raid/RaidInstance;II)Lnet/minecraft/util/math/BlockPos;",
            at = @At("RETURN"), cancellable = true)
    private static void gctcore$useRaidCenter(@Coerce Object instance, int attempts, int seconds,
                                             CallbackInfoReturnable<BlockPos> cir) {
        if (cir.getReturnValue() != null || seconds > 0) return;

        RaidSpawnContext raid = (RaidSpawnContext) instance;
        WorldServer world = raid.gctcore$raidWorld();
        BlockPos center = raid.gctcore$raidCenter();
        for (int radius = 0; radius <= 8; radius += 4) {
            for (int x = -radius; x <= radius; x += 4) {
                for (int z = -radius; z <= radius; z += 4) {
                    if (Math.max(Math.abs(x), Math.abs(z)) != radius) continue;
                    BlockPos candidate = center.add(x, 0, z);
                    if (raid.gctcore$isInRaidRange(candidate) && gctcore$isLoaded(world, candidate)) {
                        cir.setReturnValue(candidate);
                        return;
                    }
                }
            }
        }
    }

    @Redirect(method = "create", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/event/ForgeEventFactory;canEntitySpawn(Lnet/minecraft/entity/EntityLiving;Lnet/minecraft/world/World;FFFLnet/minecraft/tileentity/MobSpawnerBaseLogic;)Lnet/minecraftforge/fml/common/eventhandler/Event$Result;"),
            require = 1)
    private static Event.Result gctcore$skipRaidSpawnRules(EntityLiving entity, World world, float x, float y,
                                                          float z, MobSpawnerBaseLogic spawner) {
        return Event.Result.ALLOW;
    }

    @Inject(method = "create", at = @At("HEAD"), require = 1)
    private static void gctcore$captureRaid(@Coerce Object instance, @Coerce Object participant, BlockPos position,
                                           EntityLiving vehicle, List<?> entities, CallbackInfo ci,
                                           @Share("raidSpawn") LocalRef<RaidSpawnContext> raid) {
        raid.set((RaidSpawnContext) instance);
    }

    @WrapOperation(method = "create", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLiving;func_70058_J()Z"),
            @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLiving;isNotColliding()Z")
    }, require = 1)
    private static boolean gctcore$placeWithoutTerrainRejection(EntityLiving entity, Operation<Boolean> original,
                                                                @Share("raidSpawn") LocalRef<RaidSpawnContext> raid) {
        return RaidSpawnPlacement.moveToNearestOpenSpace(entity, raid.get());
    }

    @Unique
    private static boolean gctcore$isLoaded(WorldServer world, BlockPos pos) {
        if (world.isOutsideBuildHeight(pos) || !world.getWorldBorder().contains(pos)
                || !world.isBlockLoaded(pos)) return false;
        Chunk chunk = world.getChunkProvider().getLoadedChunk(pos.getX() >> 4, pos.getZ() >> 4);
        return chunk != null && chunk.isLoaded() && chunk.isPopulated();
    }
}
