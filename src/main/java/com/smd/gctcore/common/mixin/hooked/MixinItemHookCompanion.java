package com.smd.gctcore.common.mixin.hooked;

import com.smd.gctcore.misc.ItemRegistry;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import thecodewarrior.hooked.common.HookType;

@Pseudo
@Mixin(targets = "thecodewarrior.hooked.common.items.ItemHook$Companion", remap = false)
public abstract class MixinItemHookCompanion {
    @Inject(method = "getType", at = @At("HEAD"), cancellable = true)
    private void gctcore$recognizeVoidHook(ItemStack stack, CallbackInfoReturnable<HookType> cir) {
        if (stack != null && !stack.isEmpty() && stack.getItem() == ItemRegistry.VOID_HOOK) {
            cir.setReturnValue(HookType.ENDER);
        }
    }
}
