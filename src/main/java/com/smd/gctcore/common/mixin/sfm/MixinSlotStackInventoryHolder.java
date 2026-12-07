package com.smd.gctcore.common.mixin.sfm;

import com.smd.gctcore.common.integration.sfm.ISlotStackInventoryHolderTransfer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vswe.superfactory.components.internal.SlotStackInventoryHolder;

/**
 * Prevents item duplication in Super Factory Manager by extracting items from the source slot
 * before inserting them into the destination inventory, verifying source stack identity on each
 * extraction, and returning any unexpected insertion leftovers back to the source handler.
 */
@Mixin(value = SlotStackInventoryHolder.class, remap = false)
public abstract class MixinSlotStackInventoryHolder implements ISlotStackInventoryHolderTransfer {

    @Shadow(remap = false)
    private IItemHandler inventory;

    @Shadow(remap = false)
    private ItemStack itemStack;

    @Shadow(remap = false)
    private int sizeRemaining;

    @Shadow(remap = false)
    private int slot;

    @Shadow(remap = false)
    public abstract int getSizeRemaining();

    @Inject(
            method = "reduceAmount(I)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void gctcore$reduceAmountSafely(int amount, CallbackInfo ci) {
        if (amount <= 0 || this.getSizeRemaining() < amount) {
            ci.cancel();
            return;
        }
        int extracted = this.gctcore$extractUpTo(amount, null);
        this.sizeRemaining = Math.max(0, this.sizeRemaining - extracted);
        ci.cancel();
    }

    @Override
    public int gctcore$transferTo(IItemHandler targetInventory, int targetSlot, int maxAmount) {
        int available = this.getSizeRemaining();
        int attempt = Math.min(maxAmount, available);
        if (attempt <= 0 || this.itemStack == null || this.itemStack.isEmpty()) {
            return 0;
        }

        ItemStack simStack = this.itemStack.copy();
        simStack.setCount(attempt);
        ItemStack simLeftover = targetInventory.insertItem(targetSlot, simStack, true);
        int simLeftoverCount = (simLeftover == null || simLeftover.isEmpty()) ? 0 : simLeftover.getCount();
        int acceptable = attempt - simLeftoverCount;
        if (acceptable <= 0) {
            return 0;
        }

        ItemStack[] templateOut = new ItemStack[] { ItemStack.EMPTY };
        int extracted = this.gctcore$extractUpTo(acceptable, templateOut);
        if (extracted <= 0) {
            this.sizeRemaining = 0;
            return 0;
        }

        ItemStack toInsert = templateOut[0];
        toInsert.setCount(extracted);
        ItemStack leftover = targetInventory.insertItem(targetSlot, toInsert, false);
        int leftoverCount = (leftover == null || leftover.isEmpty()) ? 0 : leftover.getCount();
        int inserted = extracted - leftoverCount;

        if (leftoverCount > 0) {
            ItemStack unreturned = this.gctcore$returnToSource(leftover.copy());
            int unreturnedCount = (unreturned == null || unreturned.isEmpty()) ? 0 : unreturned.getCount();
            int consumed = inserted + unreturnedCount;
            this.sizeRemaining = Math.max(0, this.sizeRemaining - consumed);
        } else {
            this.sizeRemaining = Math.max(0, this.sizeRemaining - inserted);
        }

        if (extracted < acceptable) {
            this.sizeRemaining = 0;
        }

        return inserted;
    }

    @Unique
    private boolean gctcore$matchesSourceStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return this.itemStack.isItemEqual(stack) && ItemStack.areItemStackTagsEqual(this.itemStack, stack);
    }

    @Unique
    private int gctcore$extractUpTo(int maxAmount, ItemStack[] templateOut) {
        int totalExtracted = 0;
        while (totalExtracted < maxAmount) {
            ItemStack current = this.inventory.getStackInSlot(this.slot);
            if (!this.gctcore$matchesSourceStack(current)) {
                break;
            }
            int remaining = maxAmount - totalExtracted;
            ItemStack extracted = this.inventory.extractItem(this.slot, remaining, false);
            if (extracted == null || extracted.isEmpty() || extracted.getCount() <= 0) {
                break;
            }
            if (templateOut != null && templateOut[0].isEmpty()) {
                templateOut[0] = extracted.copy();
            }
            totalExtracted += extracted.getCount();
        }
        return totalExtracted;
    }

    @Unique
    private ItemStack gctcore$returnToSource(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        stack = this.inventory.insertItem(this.slot, stack, false);
        if (stack == null || stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int slots = this.inventory.getSlots();
        for (int i = 0; i < slots && stack != null && !stack.isEmpty(); i++) {
            if (i == this.slot) {
                continue;
            }
            stack = this.inventory.insertItem(i, stack, false);
        }
        return stack == null ? ItemStack.EMPTY : stack;
    }
}
