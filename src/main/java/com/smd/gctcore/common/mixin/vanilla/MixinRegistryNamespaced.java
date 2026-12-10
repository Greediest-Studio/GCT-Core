package com.smd.gctcore.common.mixin.vanilla;

import com.smd.gctcore.common.optimization.ThaumcraftCraftingAspectIndex;
import net.minecraft.util.registry.RegistryNamespaced;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Invalidates {@link ThaumcraftCraftingAspectIndex} when {@link RegistryNamespaced#register}
 * mutates the tracked crafting recipe registry directly (including same-size replacements).
 */
@Mixin(RegistryNamespaced.class)
public abstract class MixinRegistryNamespaced<K, V> {

    @Inject(method = "register", at = @At("RETURN"))
    private void gctcore$onRegister(int id, K key, V value, CallbackInfo ci) {
        ThaumcraftCraftingAspectIndex.onRegistryMutated(this);
    }
}
