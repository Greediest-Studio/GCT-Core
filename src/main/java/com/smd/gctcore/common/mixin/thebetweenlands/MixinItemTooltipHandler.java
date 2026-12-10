package com.smd.gctcore.common.mixin.thebetweenlands;

import com.smd.gctcore.common.optimization.BetweenlandsRecipeIndex;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Avoids allocating {@code stack.copy()} inside {@code ItemTooltipHandler.onItemTooltip} when
 * calling {@code PestleAndMortarRecipe.getResult(stack, stack.copy(), true)} for items that cannot
 * match any registered Pestle &amp; Mortar recipe.
 */
@Pseudo
@Mixin(targets = "thebetweenlands.client.handler.ItemTooltipHandler")
public abstract class MixinItemTooltipHandler {

    @Redirect(
            method = "onItemTooltip(Lnet/minecraftforge/event/entity/player/ItemTooltipEvent;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;copy()Lnet/minecraft/item/ItemStack;"),
            require = 0
    )
    private static ItemStack gctcore$skipCopyWhenNoPestleRecipe(ItemStack stack) {
        if (!BetweenlandsRecipeIndex.mightMatchPestleInput(stack)) {
            return ItemStack.EMPTY;
        }
        return stack.copy();
    }
}
