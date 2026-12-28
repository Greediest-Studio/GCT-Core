package com.smd.gctcore.common.mixin.endreborn;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Random;

/**
 * Shifts End Reborn's Lormyte origin by the standard +8/+8 chunk-population offset.
 * Without it, WorldGenLormyte (which expands by dx in [-5,+3], dz in [-9,+7]) frequently
 * crosses into unloaded (chunkX-1)/(chunkZ-1) chunks and causes severe cascading worldgen.
 */
@Pseudo
@Mixin(targets = "endreborn.world.OreGen", remap = false)
public abstract class MixinOreGen {

    @Redirect(
            method = "runLormyteGenerator(Lnet/minecraft/world/gen/feature/WorldGenerator;Lnet/minecraft/world/World;Ljava/util/Random;IIIII)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/gen/feature/WorldGenerator;generate(Lnet/minecraft/world/World;Ljava/util/Random;Lnet/minecraft/util/math/BlockPos;)Z",
                    remap = true
            ),
            require = 1,
            remap = false
    )
    private boolean gctcore$offsetLormyteOrigin(WorldGenerator generator, World world, Random rand, BlockPos pos) {
        return generator.generate(world, rand, pos.add(8, 0, 8));
    }
}
