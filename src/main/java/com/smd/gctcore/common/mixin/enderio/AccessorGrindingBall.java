package com.smd.gctcore.common.mixin.enderio;

import crazypants.enderio.base.recipe.IRecipeInput;
import crazypants.enderio.base.recipe.sagmill.GrindingBall;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = GrindingBall.class, remap = false)
public interface AccessorGrindingBall {
    @Accessor("ri")
    IRecipeInput gctcore$getRecipeInput();
}
