package com.smd.gctcore.common.mixin.thermalexpansion;

import com.smd.gctcore.common.optimization.SawmillRecipeIndex;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * {@code SawmillManager.initialize()} probes every {@code logWood} variant in a 1-slot crafting grid
 * via {@code ItemHelper.getCraftingResult(inv, null)}, scanning all ~20,000+ registered recipes on
 * every log (~2.6s). Building a temporary {@link SawmillRecipeIndex} during {@code initialize()}
 * preserves identical results in exact registration order at O(1) item-bucket lookup cost.
 */
@Pseudo
@Mixin(targets = "cofh.thermalexpansion.util.managers.machine.SawmillManager", remap = false)
public abstract class MixinSawmillManager {

    @Unique
    private static SawmillRecipeIndex gctcore$recipeIndex;

    @Inject(method = "initialize()V", at = @At("HEAD"))
    private static void gctcore$buildSingleInputRecipeList(CallbackInfo ci) {
        gctcore$recipeIndex = SawmillRecipeIndex.build();
    }

    @Redirect(
            method = "initialize()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcofh/core/util/helpers/ItemHelper;getCraftingResult(Lnet/minecraft/inventory/InventoryCrafting;Lnet/minecraft/world/World;)Lnet/minecraft/item/ItemStack;",
                    remap = false
            )
    )
    private static ItemStack gctcore$fastGetCraftingResult(InventoryCrafting inv, World world) {
        SawmillRecipeIndex index = gctcore$recipeIndex;
        if (index == null) {
            return CraftingManager.findMatchingResult(inv, world);
        }
        return index.findMatchingResult(inv, world);
    }

    @Inject(method = "initialize()V", at = @At("RETURN"))
    private static void gctcore$clearSingleInputRecipeList(CallbackInfo ci) {
        gctcore$recipeIndex = null;
    }
}
