package com.smd.gctcore.common.mixin.vanilla.world;

import net.minecraft.util.BitArray;
import net.minecraft.world.chunk.BlockStateContainer;
import net.minecraft.world.chunk.IBlockStatePalette;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BlockStateContainer.class)
public interface AccessorBlockStateContainer {

    @Accessor("storage")
    BitArray gctcore$getStorage();

    @Accessor("palette")
    IBlockStatePalette gctcore$getPalette();

    @Accessor("bits")
    int gctcore$getBits();
}
