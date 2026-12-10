package thebetweenlands.api.recipes;

import net.minecraft.item.ItemStack;

public interface ICompostBinRecipe {
    boolean matchesInput(ItemStack stack);
    int getCompostAmount(ItemStack stack);
    int getCompostingTime(ItemStack stack);
}
