package com.smd.gctcore.common.mixin.tconstruct;

import com.smd.gctcore.common.integration.jei.TConJeiRecipeListPool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import slimeknights.tconstruct.library.TinkerRegistry;
import slimeknights.tconstruct.library.smeltery.ICastingRecipe;
import slimeknights.tconstruct.plugin.jei.casting.CastingRecipeChecker;

import java.util.List;

/**
 * Optionally hides duplicate clay-cast tool-part casting pages in JEI/HEI while preserving
 * clay-cast creation recipes and full in-world clay cast functionality.
 */
@Mixin(value = CastingRecipeChecker.class, remap = false)
public abstract class MixinCastingRecipeChecker {

    @Redirect(
            method = "getCastingRecipes",
            at = @At(
                    value = "INVOKE",
                    target = "Lslimeknights/tconstruct/library/TinkerRegistry;getAllTableCastingRecipes()Ljava/util/List;"
            ),
            remap = false
    )
    private static List<ICastingRecipe> gctcore$filterClayCastToolParts() {
        return TConJeiRecipeListPool.filterTableCastingRecipesForJei(TinkerRegistry.getAllTableCastingRecipes());
    }
}
