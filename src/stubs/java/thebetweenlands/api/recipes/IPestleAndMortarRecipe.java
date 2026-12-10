package thebetweenlands.api.recipes;

import net.minecraft.item.ItemStack;

public interface IPestleAndMortarRecipe {
    ItemStack getOutput(ItemStack input);
    default ItemStack getOutput(ItemStack input, ItemStack output) { return getOutput(input); }
    ItemStack getInputs();
    boolean matchesOutput(ItemStack stack);
    boolean matchesInput(ItemStack stack);
    default boolean matchesInput(ItemStack input, ItemStack output, boolean inputOnly) { return matchesInput(input); }
}
