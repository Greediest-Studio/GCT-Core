package thebetweenlands.api.recipes;

import net.minecraft.item.ItemStack;

public interface IAnimatorRecipe {
    boolean matchesInput(ItemStack stack);
}
