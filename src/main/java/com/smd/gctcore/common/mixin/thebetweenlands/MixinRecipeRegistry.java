package com.smd.gctcore.common.mixin.thebetweenlands;

import com.smd.gctcore.common.optimization.BetweenlandsRecipeConflictHelper;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.registries.IForgeRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Delegates TheBetweenlands {@code RecipeRegistry.overrideConflictingRecipes} to
 * {@link BetweenlandsRecipeConflictHelper} for pre-indexed conflict pruning.
 */
@Pseudo
@Mixin(targets = "thebetweenlands.common.registries.RecipeRegistry", remap = false)
public abstract class MixinRecipeRegistry {

    @Inject(method = "overrideConflictingRecipes", at = @At("HEAD"), cancellable = true, remap = false)
    private static void gctcore$indexedOverrideConflictingRecipes(IForgeRegistry<IRecipe> registry, CallbackInfo ci) {
        ci.cancel();
        BetweenlandsRecipeConflictHelper.overrideConflictingRecipes(registry);
    }
}
