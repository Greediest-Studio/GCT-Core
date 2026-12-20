package com.smd.gctcore.common.mixin.tconstruct;

import com.smd.gctcore.common.config.GCTMixinConfig;
import com.smd.gctcore.common.optimization.TinkerRecipeMemoryOptimizer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.mantle.util.RecipeMatch;
import slimeknights.tconstruct.library.materials.Material;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;

/**
 * Optimizes {@link TinkerSmeltery#registerToolpartMeltingCasting(Material)} and
 * {@link TinkerSmeltery#registerOredictMeltingCasting} to consolidate N_materials x N_parts
 * cast-creation recipes and pool immutable cast/fluid objects.
 */
@Mixin(value = TinkerSmeltery.class, remap = false)
public abstract class MixinTinkerSmelteryRecipes {

    @Inject(
            method = "registerToolpartMeltingCasting(Lslimeknights/tconstruct/library/materials/Material;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void gctcore$optimizeToolpartMeltingCasting(Material material, CallbackInfo ci) {
        if (!GCTMixinConfig.enableTinkerRecipeMemoryOptimization) {
            return;
        }
        TinkerRecipeMemoryOptimizer.registerToolpartMeltingCastingOptimized(material);
        ci.cancel();
    }

    @Redirect(
            method = "registerOredictMeltingCasting(Lnet/minecraftforge/fluids/Fluid;Ljava/lang/String;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lslimeknights/mantle/util/RecipeMatch;ofNBT(Lnet/minecraft/item/ItemStack;)Lslimeknights/mantle/util/RecipeMatch;"
            ),
            remap = false
    )
    private static RecipeMatch gctcore$internOredictCastMatch(ItemStack castStack) {
        if (!GCTMixinConfig.enableTinkerRecipeMemoryOptimization) {
            return RecipeMatch.ofNBT(castStack);
        }
        return TinkerRecipeMemoryOptimizer.internOredictCastMatch(castStack);
    }
}
