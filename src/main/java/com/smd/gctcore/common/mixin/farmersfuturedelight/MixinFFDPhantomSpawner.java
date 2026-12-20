package com.smd.gctcore.common.mixin.farmersfuturedelight;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.xalcon.torchmaster.common.ModCaps;
import net.xalcon.torchmaster.common.TorchmasterConfig;
import net.xalcon.torchmaster.common.logic.ITorchRegistryContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** FFD checks one position per phantom group before spawning the entities directly. */
@Pseudo
@Mixin(targets = "xy177.farmersfuturedelight.common.FFDPhantomSpawner", remap = false)
abstract class MixinFFDPhantomSpawner {

    @Inject(
            method = "isValidSpawnBlock(Lnet/minecraft/world/WorldServer;Lnet/minecraft/util/math/BlockPos;)Z",
            at = @At("HEAD"),
            cancellable = true,
            require = 1
    )
    private static void gctcore$checkMegaTorches(WorldServer world, BlockPos spawn,
                                                 CallbackInfoReturnable<Boolean> cir) {
        int range = TorchmasterConfig.MegaTorchRange;
        if (range < 0 || world == null || spawn == null || ModCaps.TORCH_REGISTRY_CONTAINER == null) {
            return;
        }
        ITorchRegistryContainer container = world.getCapability(ModCaps.TORCH_REGISTRY_CONTAINER, null);
        if (container == null || container.getMegaTorchRegistry() == null) {
            return;
        }

        // Keep the inclusive X/Z footprint of Torchmaster's cubic check at every height.
        int x = spawn.getX();
        int z = spawn.getZ();
        for (BlockPos torch : container.getMegaTorchRegistry().getEntries()) {
            if (Math.abs((long) x - torch.getX()) <= range && Math.abs((long) z - torch.getZ()) <= range) {
                cir.setReturnValue(false);
                return;
            }
        }
    }
}
