package com.smd.gctcore.common.mixin.tconstruct;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import slimeknights.tconstruct.library.TinkerRegistry;
import slimeknights.tconstruct.library.smeltery.ICastingRecipe;
import slimeknights.tconstruct.library.smeltery.MeltingRecipe;

import java.util.List;

@Mixin(value = TinkerRegistry.class, remap = false)
public interface AccessorTinkerRegistry {

    @Accessor("meltingRegistry")
    static List<MeltingRecipe> gctcore$getMeltingRegistry() {
        throw new AssertionError("Mixin accessor");
    }

    @Accessor("tableCastRegistry")
    static List<ICastingRecipe> gctcore$getTableCastRegistry() {
        throw new AssertionError("Mixin accessor");
    }
}
