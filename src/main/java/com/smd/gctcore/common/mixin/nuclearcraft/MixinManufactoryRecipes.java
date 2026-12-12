package com.smd.gctcore.common.mixin.nuclearcraft;

import com.smd.gctcore.common.optimization.LogRecipeCandidates;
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

@Pseudo
@Mixin(targets = "nc.recipe.processor.ManufactoryRecipes", remap = false)
public abstract class MixinManufactoryRecipes {
    @Unique private LogRecipeCandidates gctcore$logCandidates;

    @Redirect(method = "addLogRecipes", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/item/crafting/CraftingManager;findMatchingResult(Lnet/minecraft/inventory/InventoryCrafting;Lnet/minecraft/world/World;)Lnet/minecraft/item/ItemStack;"), require = 0)
    private ItemStack gctcore$matchSingleLog(InventoryCrafting grid, World world) {
        if (grid.getStackInSlot(0).isEmpty()) return CraftingManager.findMatchingResult(grid, world);
        if (gctcore$logCandidates == null) gctcore$logCandidates = new LogRecipeCandidates(CraftingManager.REGISTRY);
        return gctcore$logCandidates.find(grid, world);
    }

    @Inject(method = "addLogRecipes", at = @At("RETURN"), require = 0)
    private void gctcore$releaseCandidates(CallbackInfo ci) {
        gctcore$logCandidates = null;
    }
}
