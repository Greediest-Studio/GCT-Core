package com.smd.gctcore.common.mixin.enderio;

import com.enderio.core.common.util.stackable.Things;
import crazypants.enderio.base.recipe.ThingsRecipeInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = ThingsRecipeInput.class, remap = false)
public interface AccessorThingsRecipeInput {
    @Accessor("things")
    Things gctcore$getThings();
}
