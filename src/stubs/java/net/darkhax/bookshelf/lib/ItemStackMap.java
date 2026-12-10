package net.darkhax.bookshelf.lib;

import net.minecraft.item.ItemStack;

import java.util.HashMap;

public class ItemStackMap<T> extends HashMap<ItemStack, T> {

    public static final IStackComparator SIMILAR = null;
    public static final IStackComparator SIMILAR_WITH_SIZE = null;
    public static final IStackComparator SIMILAR_WITH_NBT = null;

    private final IStackComparator comparator;

    public ItemStackMap(IStackComparator comparator) {
        this.comparator = comparator;
    }

    public interface IStackComparator {
        boolean isValid(ItemStack entryStack, Object other);
    }
}
