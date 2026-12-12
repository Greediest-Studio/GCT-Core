package com.smd.gctcore.common.mixin.tconstruct;

import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Pseudo
@Mixin(targets = "slimeknights.mantle.util.RecipeMatch$ItemCombination", remap = false)
public abstract class MixinMantleItemCombination {
    @Shadow @Final protected NonNullList<ItemStack> itemStacks;

    @Inject(method = "matches(Lnet/minecraft/util/NonNullList;)Ljava/util/Optional;", at = @At("HEAD"), cancellable = true)
    private void gctcore$rejectMissingMaterial(NonNullList<ItemStack> inputs, CallbackInfoReturnable<Optional<?>> cir) {
        // Mantle needs a distinct input for every non-empty requirement. Leave NBT and consumption to Mantle.
        int required = 0;
        for (int i = 0; i < itemStacks.size(); i++) {
            ItemStack needed = itemStacks.get(i);
            if (needed.isEmpty()) continue;
            if (++required > inputs.size()) {
                cir.setReturnValue(Optional.empty());
                return;
            }
            if (required != 1) continue;
            int j = 0;
            while (j < inputs.size() && !ItemStack.areItemsEqual(needed, inputs.get(j))) j++;
            if (j == inputs.size()) {
                cir.setReturnValue(Optional.empty());
                return;
            }
        }
    }
}
