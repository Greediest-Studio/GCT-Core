package com.smd.gctcore.common.mixin.vanilla.world;

import net.minecraft.block.state.IBlockState;
import net.minecraft.world.chunk.BlockStatePaletteLinear;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BlockStatePaletteLinear.class)
public interface AccessorBlockStatePaletteLinear {

    @Accessor("states")
    IBlockState[] gctcore$getStates();

    @Accessor("arraySize")
    int gctcore$getArraySize();
}
