package com.smd.gctcore.common.mixin.modtweaker;

import com.blamejared.compat.tconstruct.recipes.CastingRecipeTweaker;
import com.smd.gctcore.common.optimization.ModTweakerCastingIndex;
import com.smd.gctcore.common.optimization.VersionedLinkedHashMap;
import crafttweaker.api.item.IItemStack;
import crafttweaker.api.liquid.ILiquidStack;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.events.TinkerRegisterEvent;
import slimeknights.tconstruct.library.smeltery.CastingRecipe;

import java.util.Map;

/**
 * Optimizes ModTweaker's {@code Casting.onTinkerRegister} (Table &amp; Basin) using
 * {@link VersionedLinkedHashMap} + {@link ModTweakerCastingIndex} so cache validation and
 * non-matching recipe skips are strictly O(1) with zero {@code ItemStack.copy()}.
 */
@Pseudo
@Mixin(targets = "com.blamejared.compat.tconstruct.Casting", remap = false)
public abstract class MixinCasting {

    @Shadow
    @Final
    @Mutable
    public static Map<IItemStack, ILiquidStack> REMOVED_RECIPES_TABLE;

    @Shadow
    @Final
    @Mutable
    public static Map<IItemStack, ILiquidStack> REMOVED_RECIPES_BASIN;

    @Unique
    private static ModTweakerCastingIndex gctcore$tableIndex;

    @Unique
    private static ModTweakerCastingIndex gctcore$basinIndex;

    @Inject(method = "<clinit>", at = @At("TAIL"), remap = false)
    private static void gctcore$wrapRemovedMaps(CallbackInfo ci) {
        if (REMOVED_RECIPES_TABLE != null && !(REMOVED_RECIPES_TABLE instanceof VersionedLinkedHashMap)) {
            REMOVED_RECIPES_TABLE = new VersionedLinkedHashMap<>(REMOVED_RECIPES_TABLE);
        }
        if (REMOVED_RECIPES_BASIN != null && !(REMOVED_RECIPES_BASIN instanceof VersionedLinkedHashMap)) {
            REMOVED_RECIPES_BASIN = new VersionedLinkedHashMap<>(REMOVED_RECIPES_BASIN);
        }
    }

    @Inject(
            method = "onTinkerRegister(Lslimeknights/tconstruct/library/events/TinkerRegisterEvent$TableCastingRegisterEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void gctcore$fastTableRegister(TinkerRegisterEvent.TableCastingRegisterEvent event, CallbackInfo ci) {
        ci.cancel();
        Object raw = event.getRecipe();
        if (raw instanceof CastingRecipeTweaker || !(raw instanceof CastingRecipe)) {
            return;
        }
        Map<IItemStack, ILiquidStack> removed = REMOVED_RECIPES_TABLE;
        if (removed == null || removed.isEmpty()) {
            return;
        }
        CastingRecipe recipe = (CastingRecipe) raw;
        ItemStack result = recipe.getResult();
        if (result == null || result.isEmpty()) {
            return;
        }
        ModTweakerCastingIndex index = gctcore$tableIndex;
        if (index == null || !index.matchesSnapshot(removed)) {
            index = ModTweakerCastingIndex.build(removed);
            gctcore$tableIndex = index;
        }
        if (index.shouldCancel(result, recipe.getFluid())) {
            event.setCanceled(true);
        }
    }

    @Inject(
            method = "onTinkerRegister(Lslimeknights/tconstruct/library/events/TinkerRegisterEvent$BasinCastingRegisterEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void gctcore$fastBasinRegister(TinkerRegisterEvent.BasinCastingRegisterEvent event, CallbackInfo ci) {
        ci.cancel();
        Object raw = event.getRecipe();
        if (raw instanceof CastingRecipeTweaker || !(raw instanceof CastingRecipe)) {
            return;
        }
        Map<IItemStack, ILiquidStack> removed = REMOVED_RECIPES_BASIN;
        if (removed == null || removed.isEmpty()) {
            return;
        }
        CastingRecipe recipe = (CastingRecipe) raw;
        ItemStack result = recipe.getResult();
        if (result == null || result.isEmpty()) {
            return;
        }
        ModTweakerCastingIndex index = gctcore$basinIndex;
        if (index == null || !index.matchesSnapshot(removed)) {
            index = ModTweakerCastingIndex.build(removed);
            gctcore$basinIndex = index;
        }
        if (index.shouldCancel(result, recipe.getFluid())) {
            event.setCanceled(true);
        }
    }
}
