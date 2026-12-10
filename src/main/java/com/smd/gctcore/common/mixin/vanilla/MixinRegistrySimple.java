package com.smd.gctcore.common.mixin.vanilla;

import com.smd.gctcore.common.optimization.ThaumcraftCraftingAspectIndex;
import net.minecraft.util.registry.RegistrySimple;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Invalidates {@link ThaumcraftCraftingAspectIndex} when {@link RegistrySimple#putObject}
 * mutates the tracked crafting recipe registry directly (including same-size replacements).
 */
@Mixin(RegistrySimple.class)
public abstract class MixinRegistrySimple<K, V> {

    @Inject(method = "putObject", at = @At("RETURN"))
    private void gctcore$onPutObject(K key, V value, CallbackInfo ci) {
        ThaumcraftCraftingAspectIndex.onRegistryMutated(this);
    }
}
