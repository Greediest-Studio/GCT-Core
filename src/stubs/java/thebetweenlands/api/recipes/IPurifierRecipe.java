package thebetweenlands.api.recipes;

import net.minecraft.item.ItemStack;

public interface IPurifierRecipe {
    ItemStack getOutput(ItemStack input);
    boolean matchesInput(ItemStack stack);
}
