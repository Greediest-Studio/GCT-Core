package com.smd.gctcore.common.mixin.zenrecipereloading;

import WayofTime.bloodmagic.api.impl.BloodMagicRecipeRegistrar;
import WayofTime.bloodmagic.api.impl.recipe.RecipeAlchemyTable;
import WayofTime.bloodmagic.api.impl.recipe.RecipeBloodAltar;
import WayofTime.bloodmagic.api.impl.recipe.RecipeTartaricForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;

@Mixin(value = BloodMagicRecipeRegistrar.class, remap = false)
public interface AccessorBloodMagicRecipeRegistrar {

    @Accessor("tartaricForgeRecipes")
    Set<RecipeTartaricForge> gctcore$getTartaricForgeRecipes();

    @Accessor("alchemyRecipes")
    Set<RecipeAlchemyTable> gctcore$getAlchemyRecipes();

    @Accessor("altarRecipes")
    Set<RecipeBloodAltar> gctcore$getAltarRecipes();
}
