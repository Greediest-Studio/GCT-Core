package com.smd.gctcore.common.mixin.botania;

import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.botania.api.state.BotaniaStateProps;
import vazkii.botania.api.state.enums.PoolVariant;
import vazkii.botania.common.block.tile.mana.TilePool;

@Mixin(TilePool.class)
public abstract class MixinTilePool extends TileEntity {
    @Unique
    private static final int FABULOUS_CAPACITY = 5_000_000;

    @Shadow(remap = false)
    public int manaCap;

    @Inject(method = "func_73660_a()V", at = @At("HEAD"), remap = false, require = 1)
    private void gctcore$fixFabulousCapacityBeforeTick(CallbackInfo ci) {
        gctcore$fixFabulousCapacity();
    }

    @Inject(method = "readPacketNBT", at = @At("RETURN"), remap = false, require = 1)
    private void gctcore$fixFabulousCapacityAfterRead(NBTTagCompound nbt, CallbackInfo ci) {
        gctcore$fixFabulousCapacity();
    }

    @Unique
    private void gctcore$fixFabulousCapacity() {
        if (manaCap == FABULOUS_CAPACITY || getWorld() == null) {
            return;
        }
        IBlockState state = getWorld().getBlockState(getPos());
        if (state.getPropertyKeys().contains(BotaniaStateProps.POOL_VARIANT)
                && state.getValue(BotaniaStateProps.POOL_VARIANT) == PoolVariant.FABULOUS) {
            manaCap = FABULOUS_CAPACITY;
        }
    }
}
