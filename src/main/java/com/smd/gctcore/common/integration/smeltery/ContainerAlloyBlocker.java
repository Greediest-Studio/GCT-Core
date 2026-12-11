package com.smd.gctcore.common.integration.smeltery;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerAlloyBlocker extends Container {
    private final TileAlloyBlocker blocker;

    public ContainerAlloyBlocker(InventoryPlayer inventory, TileAlloyBlocker blocker) {
        this.blocker = blocker;
        for(int row = 0; row < 3; row++) {
            for(int col = 0; col < 9; col++) {
                addSlotToContainer(new Slot(inventory, 9 + row * 9 + col, 8 + col * 18, 86 + row * 18));
            }
        }
        for(int col = 0; col < 9; col++) {
            addSlotToContainer(new Slot(inventory, col, 8 + col * 18, 144));
        }
    }

    public TileAlloyBlocker getBlocker() {
        return blocker;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return blocker.getWorld() == player.world && player.world.getTileEntity(blocker.getPos()) == blocker
                && player.getDistanceSqToCenter(blocker.getPos()) <= 64.0;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        return ItemStack.EMPTY;
    }
}
