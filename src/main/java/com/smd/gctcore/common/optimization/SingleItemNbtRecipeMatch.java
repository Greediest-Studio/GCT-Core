package com.smd.gctcore.common.optimization;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import slimeknights.mantle.util.RecipeMatch;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Lightweight single-item exact-NBT {@link RecipeMatch} replacing single-element
 * {@link RecipeMatch.ItemCombination} for 1-item melting and casting recipes.
 *
 * <p>Matches and consumes exactly 1 item per matching input stack (identical to single-element
 * {@link RecipeMatch.ItemCombination}). Avoids allocating a {@link NonNullList}, backing
 * {@code ArrayList}, {@code Object[]}, and defensive {@code ImmutableList} on every lookup.
 */
public final class SingleItemNbtRecipeMatch extends RecipeMatch {

    private final ItemStack template;
    private final List<ItemStack> inputsView;

    private SingleItemNbtRecipeMatch(ItemStack template, int amountMatched) {
        super(amountMatched, 0);
        if (template == null || template.isEmpty()) {
            this.template = ItemStack.EMPTY;
            this.inputsView = Collections.emptyList();
        } else {
            this.template = template;
            this.inputsView = Collections.singletonList(this.template);
        }
    }

    /**
     * Wraps a freshly created, read-only {@link ItemStack} owned by the caller without copying it
     * when {@code count == 1}. If {@code count != 1}, copies and normalizes to {@code count = 1}
     * so {@link #getInputs()} accurately reflects single-item consumption.
     */
    public static SingleItemNbtRecipeMatch ofOwned(ItemStack ownedTemplate, int amountMatched) {
        if (ownedTemplate == null || ownedTemplate.isEmpty()) {
            return new SingleItemNbtRecipeMatch(ItemStack.EMPTY, amountMatched);
        }
        if (ownedTemplate.getCount() != 1) {
            return ofCopy(ownedTemplate, amountMatched);
        }
        return new SingleItemNbtRecipeMatch(ownedTemplate, amountMatched);
    }

    /**
     * Wraps a defensive copy of {@code template} normalized to {@code count = 1} so external
     * mutations cannot corrupt the match.
     */
    public static SingleItemNbtRecipeMatch ofCopy(ItemStack template, int amountMatched) {
        if (template == null || template.isEmpty()) {
            return new SingleItemNbtRecipeMatch(ItemStack.EMPTY, amountMatched);
        }
        ItemStack copy = template.copy();
        copy.setCount(1);
        return new SingleItemNbtRecipeMatch(copy, amountMatched);
    }

    public ItemStack getTemplate() {
        return this.template;
    }

    @Override
    public Optional<Match> matches(NonNullList<ItemStack> stacks) {
        if (this.template.isEmpty()) {
            return Optional.of(new Match(Collections.emptyList(), this.amountMatched));
        }
        if (stacks == null || stacks.isEmpty()) {
            return Optional.empty();
        }
        for (int i = 0, size = stacks.size(); i < size; i++) {
            ItemStack stack = stacks.get(i);
            if (!stack.isEmpty()
                    && ItemStack.areItemsEqual(this.template, stack)
                    && ItemStack.areItemStackTagsEqual(this.template, stack)) {
                ItemStack copy = stack.copy();
                copy.setCount(1);
                return Optional.of(new Match(Collections.singletonList(copy), this.amountMatched));
            }
        }
        return Optional.empty();
    }

    @Override
    public List<ItemStack> getInputs() {
        return this.inputsView;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof SingleItemNbtRecipeMatch)) {
            return false;
        }
        SingleItemNbtRecipeMatch other = (SingleItemNbtRecipeMatch) obj;
        if (this.amountMatched != other.amountMatched) {
            return false;
        }
        if (this.template.isEmpty()) {
            return other.template.isEmpty();
        }
        return ItemStack.areItemsEqual(this.template, other.template)
                && ItemStack.areItemStackTagsEqual(this.template, other.template);
    }

    @Override
    public int hashCode() {
        int result = this.amountMatched;
        if (!this.template.isEmpty()) {
            net.minecraft.item.Item item = this.template.getItem();
            result = 31 * result + System.identityHashCode(item);
            result = 31 * result + this.template.getMetadata();
            NBTTagCompound tag = this.template.getTagCompound();
            result = 31 * result + (tag != null ? tag.hashCode() : 0);
        }
        return result;
    }
}
