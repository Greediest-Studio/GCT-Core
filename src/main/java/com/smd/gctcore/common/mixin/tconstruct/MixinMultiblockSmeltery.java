package com.smd.gctcore.common.mixin.tconstruct;

import com.smd.gctcore.common.integration.smeltery.BlockAlloyControl;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.smeltery.multiblock.MultiblockSmeltery;
import slimeknights.tconstruct.smeltery.multiblock.MultiblockTinker;
import slimeknights.tconstruct.smeltery.tileentity.TileMultiblock;

@Mixin(value = MultiblockSmeltery.class, remap = false)
public abstract class MixinMultiblockSmeltery extends MultiblockTinker {
    protected MixinMultiblockSmeltery(TileMultiblock<?> tile, boolean hasFloor,
                                     boolean hasFrame, boolean hasCeiling) {
        super(tile, hasFloor, hasFrame, hasCeiling);
    }

    @Inject(method = {"isValidBlock", "isFloorBlock"}, at = @At("HEAD"), cancellable = true)
    private void gctcore_allowAlloyControls(World world, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (world.isBlockLoaded(pos) && world.getBlockState(pos).getBlock() instanceof BlockAlloyControl) {
            cir.setReturnValue(isValidSlave(world, pos));
        }
    }
}
