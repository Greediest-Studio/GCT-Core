package com.smd.gctcore.common.integration.thermalexpansion;

import cofh.core.util.helpers.AugmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;

import javax.annotation.Nullable;

public final class TierIngredient extends Ingredient {
    private final int level;

    public TierIngredient(ItemStack example, int level) {
        super(example);
        this.level = level;
    }

    @Override
    public boolean apply(@Nullable ItemStack stack) {
        return stack != null && !stack.isEmpty() && super.apply(stack)
                && !AugmentHelper.isCreative(stack) && AugmentHelper.getLevel(stack) == level;
    }

    @Override
    public boolean isSimple() {
        return false;
    }
}
