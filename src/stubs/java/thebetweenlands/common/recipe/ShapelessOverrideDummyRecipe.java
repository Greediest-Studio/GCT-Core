package thebetweenlands.common.recipe;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import net.minecraftforge.common.crafting.IShapedRecipe;
import net.minecraftforge.registries.IForgeRegistryEntry;

public class ShapelessOverrideDummyRecipe extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {

    public ShapelessOverrideDummyRecipe(IRecipe overriding, IRecipe overridden) {
    }

    @Override
    public boolean matches(InventoryCrafting inv, World worldIn) {
        return false;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inv) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canFit(int width, int height) {
        return false;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return ItemStack.EMPTY;
    }

    public static class ShapedOverrideDummyRecipe extends ShapelessOverrideDummyRecipe implements IShapedRecipe {

        public ShapedOverrideDummyRecipe(IRecipe overriding, IShapedRecipe overridden) {
            super(overriding, overridden);
        }

        @Override
        public int getRecipeWidth() {
            return 0;
        }

        @Override
        public int getRecipeHeight() {
            return 0;
        }
    }
}
