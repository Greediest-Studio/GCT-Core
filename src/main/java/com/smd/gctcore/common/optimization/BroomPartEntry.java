package com.smd.gctcore.common.optimization;

import net.minecraft.item.ItemStack;

/** 不依赖 EvilCraft 的部件类型，保留可选模组的按需加载。 */
public final class BroomPartEntry {
    public final Object part;
    public final ItemStack stack;

    public BroomPartEntry(Object part, ItemStack stack) {
        this.part = part;
        this.stack = stack;
    }
}
