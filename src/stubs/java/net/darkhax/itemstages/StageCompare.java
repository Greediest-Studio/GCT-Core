package net.darkhax.itemstages;

import net.darkhax.bookshelf.lib.ItemStackMap;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;

public class StageCompare implements ItemStackMap.IStackComparator {

    public static final ItemStackMap.IStackComparator INSTANCE = new StageCompare();

    @Override
    public boolean isValid(ItemStack entryStack, Object other) {
        throw new UnsupportedOperationException("Compile-time stub");
    }

    public static boolean arePartiallySimilar(NBTBase first, NBTBase second) {
        throw new UnsupportedOperationException("Compile-time stub");
    }
}
