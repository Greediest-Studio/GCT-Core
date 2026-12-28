package com.smd.gctcore.common.mixin.endreborn;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Prevents End Reborn's WorldGenLormyte from querying or modifying blocks in unloaded chunks
 * during its 512-iteration crystal scatter loop, eliminating cascading chunk generation.
 */
@Pseudo
@Mixin(targets = "endreborn.world.WorldGenLormyte", remap = false)
public abstract class MixinWorldGenLormyte {

    @Redirect(
            method = {
                    "func_180709_b(Lnet/minecraft/world/World;Ljava/util/Random;Lnet/minecraft/util/math/BlockPos;)Z",
                    "generate(Lnet/minecraft/world/World;Ljava/util/Random;Lnet/minecraft/util/math/BlockPos;)Z"
            },
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;isAirBlock(Lnet/minecraft/util/math/BlockPos;)Z",
                    remap = true
            ),
            require = 2,
            remap = false
    )
    private boolean gctcore$guardUnloadedLormyteAirCheck(World world, BlockPos pos) {
        return pos.getY() < 0 || pos.getY() >= 256 || !world.isBlockLoaded(pos, false) || world.isAirBlock(pos);
    }
}
