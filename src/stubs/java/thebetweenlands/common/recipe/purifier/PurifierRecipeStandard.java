package thebetweenlands.common.recipe.purifier;

import net.minecraft.item.ItemStack;
import thebetweenlands.api.recipes.IPurifierRecipe;

public class PurifierRecipeStandard implements IPurifierRecipe {
    public ItemStack getInput() { return ItemStack.EMPTY; }
    @Override public ItemStack getOutput(ItemStack input) { return ItemStack.EMPTY; }
    @Override public boolean matchesInput(ItemStack stack) { return false; }
}
