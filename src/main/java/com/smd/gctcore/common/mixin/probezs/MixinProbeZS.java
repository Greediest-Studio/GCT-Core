package com.smd.gctcore.common.mixin.probezs;

import crafttweaker.api.item.IItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Objects;

/**
 * Empty stacks become null CraftTweaker items, which ProbeZS cannot export.
 * Empty ore dictionary entries also pass null to the item name helper.
 */
@Pseudo
@Mixin(targets = "youyihj.probezs.ProbeZS", remap = false)
public abstract class MixinProbeZS {

    @Inject(
            method = "safeGetItemRegistry()Ljava/util/List;",
            at = @At("RETURN"),
            remap = false,
            require = 1
    )
    private static void gctcore$removeNullItems(CallbackInfoReturnable<List<IItemStack>> cir) {
        cir.getReturnValue().removeIf(Objects::isNull);
    }

    @Inject(
            method = "safeGetItemName(Lcrafttweaker/api/item/IItemStack;)Ljava/lang/String;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private static void gctcore$handleMissingItemName(IItemStack item, CallbackInfoReturnable<String> cir) {
        if (item == null) {
            cir.setReturnValue("ERROR");
        }
    }
}
