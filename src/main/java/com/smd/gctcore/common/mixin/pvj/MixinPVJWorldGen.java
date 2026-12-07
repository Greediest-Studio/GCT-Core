package com.smd.gctcore.common.mixin.pvj;

import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * PVJWorldGen.shouldGenHere compares {@code world.provider == DimensionManager.getProvider(dim)}
 * and returns {@code false} when catching {@link NullPointerException}. If any blacklisted
 * dimension has not been loaded yet, {@code DimensionManager.getProvider(dim)} throws an NPE
 * and aborts all PVJ worldgen even in non-blacklisted dimensions.
 */
@Pseudo
@Mixin(targets = "vibrantjourneys.init.PVJWorldGen", remap = false)
public abstract class MixinPVJWorldGen {

    @Inject(
            method = "shouldGenHere(ILnet/minecraft/world/World;)Z",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private static void gctcore$checkDimensionIdDirectly(int dim, World world, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(world != null && world.provider != null && world.provider.getDimension() != dim);
    }
}
