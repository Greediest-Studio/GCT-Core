package com.smd.gctcore.common.mixin.tconstruct;

import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import slimeknights.mantle.util.RecipeMatch;

import java.util.List;

@Mixin(value = RecipeMatch.Oredict.class, remap = false)
public interface AccessorRecipeMatchOredict {

    @Accessor("oredictEntry")
    List<ItemStack> gctcore$getOredictEntry();
}
