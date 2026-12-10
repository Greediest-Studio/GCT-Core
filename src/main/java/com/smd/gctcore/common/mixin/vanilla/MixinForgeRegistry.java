package com.smd.gctcore.common.mixin.vanilla;

import com.smd.gctcore.common.optimization.ThaumcraftCraftingAspectIndex;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.IForgeRegistryEntry;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Invalidates {@link ThaumcraftCraftingAspectIndex} on any mutation (including same-size
 * recipe replacement and GroovyScript reload freeze/unfreeze) to the {@link IRecipe} ForgeRegistry.
 * Deliberately avoids touching {@code ids} or {@code availabilityMap} to stay compatible with Cleanroom-Turbo.
 */
@Mixin(value = ForgeRegistry.class, remap = false)
public abstract class MixinForgeRegistry<V extends IForgeRegistryEntry<V>> {

    @Shadow
    @Final
    private Class<V> superType;

    @Unique
    private void gctcore$invalidateIfRecipes() {
        if (this.superType == IRecipe.class) {
            ThaumcraftCraftingAspectIndex.invalidate();
        }
    }

    @Inject(
            method = "add(ILnet/minecraftforge/registries/IForgeRegistryEntry;Ljava/lang/String;)I",
            at = @At("RETURN"),
            remap = false
    )
    private void gctcore$onAdd(int id, V value, String owner, CallbackInfoReturnable<Integer> cir) {
        gctcore$invalidateIfRecipes();
    }

    @Inject(method = "remove", at = @At("RETURN"), remap = false)
    private void gctcore$onRemove(ResourceLocation key, CallbackInfoReturnable<V> cir) {
        gctcore$invalidateIfRecipes();
    }

    @Inject(method = "clear", at = @At("RETURN"), remap = false)
    private void gctcore$onClear(CallbackInfo ci) {
        gctcore$invalidateIfRecipes();
    }

    @Inject(method = "sync", at = @At("RETURN"), remap = false)
    private void gctcore$onSync(ResourceLocation name, ForgeRegistry<V> from, CallbackInfo ci) {
        gctcore$invalidateIfRecipes();
    }

    @Inject(method = "markDummy", at = @At("RETURN"), remap = false)
    private void gctcore$onMarkDummy(ResourceLocation key, int id, CallbackInfoReturnable<Boolean> cir) {
        gctcore$invalidateIfRecipes();
    }

    @Inject(method = "freeze", at = @At("RETURN"), remap = false)
    private void gctcore$onFreeze(CallbackInfo ci) {
        gctcore$invalidateIfRecipes();
    }

    @Inject(method = "unfreeze", at = @At("RETURN"), remap = false)
    private void gctcore$onUnfreeze(CallbackInfo ci) {
        gctcore$invalidateIfRecipes();
    }
}
