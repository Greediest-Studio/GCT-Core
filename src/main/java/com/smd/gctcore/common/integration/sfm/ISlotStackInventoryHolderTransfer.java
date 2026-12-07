package com.smd.gctcore.common.integration.sfm;

import net.minecraftforge.items.IItemHandler;

/**
 * Bridge interface implemented by {@code MixinSlotStackInventoryHolder} to expose safe
 * simulate-extract-insert transfers to {@code MixinCommandExecutor}.
 */
public interface ISlotStackInventoryHolderTransfer {

    int gctcore$transferTo(IItemHandler targetInventory, int targetSlot, int maxAmount);
}
