package com.smd.gctcore.common.mixin.sfm;

import com.smd.gctcore.common.integration.sfm.ISlotStackInventoryHolderTransfer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vswe.superfactory.components.CommandExecutor;
import vswe.superfactory.components.ComponentMenu;
import vswe.superfactory.components.ComponentMenuStuff;
import vswe.superfactory.components.internal.IItemBufferElement;
import vswe.superfactory.components.internal.IItemBufferSubElement;
import vswe.superfactory.components.internal.ItemBufferElement;
import vswe.superfactory.components.internal.ItemSetting;
import vswe.superfactory.components.internal.OutputItemCounter;
import vswe.superfactory.components.internal.SideSlotTarget;
import vswe.superfactory.components.internal.SlotInventoryHolder;

import java.util.List;

/**
 * Routes {@code SlotStackInventoryHolder} transfers through
 * {@link ISlotStackInventoryHolderTransfer#gctcore$transferTo(IItemHandler, int, int)} so that
 * items are extracted from the source inventory before being inserted into the destination slot.
 */
@Mixin(value = CommandExecutor.class, remap = false)
public abstract class MixinCommandExecutor {

    @Shadow(remap = false)
    @Final
    private List<ItemBufferElement> itemBuffer;

    @Shadow(remap = false)
    private ItemSetting getStackSetting(ComponentMenu menuItem, ItemStack itemStack) {
        throw new AssertionError();
    }

    @Inject(
            method = "insertItemsFromInputBufferElement(Lvswe/superfactory/components/ComponentMenuStuff;Ljava/util/List;Ljava/util/List;Lvswe/superfactory/components/internal/SlotInventoryHolder;Lvswe/superfactory/components/internal/IItemBufferElement;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void gctcore$insertItemsFromInputBufferElement(
            ComponentMenuStuff menuItem,
            List<SlotInventoryHolder> inventories,
            List<OutputItemCounter> outputCounters,
            SlotInventoryHolder inventoryHolder,
            IItemBufferElement itemBufferElement,
            CallbackInfo ci
    ) {
        itemBufferElement.prepareSubElements();
        IItemBufferSubElement subElement;
        int remaining;
        while ((subElement = itemBufferElement.getSubElement()) != null && (remaining = subElement.getSizeRemaining()) > 0) {
            ItemStack stackInBuffer = subElement.getItemStack();
            ItemSetting setting = this.getStackSetting(menuItem, stackInBuffer);
            if (setting == null && menuItem.useWhiteList()) {
                continue;
            }
            if (setting != null && !menuItem.useWhiteList() && !setting.isLimitedByAmount()) {
                continue;
            }

            OutputItemCounter outputItemCounter = null;
            for (OutputItemCounter counter : outputCounters) {
                if (counter.areSettingsSame(setting)) {
                    outputItemCounter = counter;
                    break;
                }
            }
            if (outputItemCounter == null) {
                outputItemCounter = new OutputItemCounter(
                        this.itemBuffer,
                        inventories,
                        inventoryHolder,
                        setting,
                        menuItem.useWhiteList()
                );
                outputCounters.add(outputItemCounter);
            }

            for (SideSlotTarget sideSlotTarget : inventoryHolder.getValidSlots().values()) {
                IItemHandler inventory = inventoryHolder.getInventory(sideSlotTarget.getSide());
                if (inventory == null) {
                    continue;
                }
                for (int slot : sideSlotTarget.getSlots()) {
                    int moveCount = remaining;
                    moveCount = outputItemCounter.retrieveItemCount(moveCount);
                    moveCount = itemBufferElement.retrieveItemCount(moveCount);
                    if (moveCount == 0) {
                        continue;
                    }

                    if (subElement instanceof ISlotStackInventoryHolderTransfer) {
                        moveCount = ((ISlotStackInventoryHolderTransfer) subElement).gctcore$transferTo(inventory, slot, moveCount);
                        if (moveCount <= 0) {
                            if (subElement.getSizeRemaining() > 0) {
                                continue;
                            }
                            remaining = 0;
                        } else {
                            remaining = subElement.getSizeRemaining();
                            itemBufferElement.decreaseStackSize(moveCount);
                            outputItemCounter.modifyStackSize(moveCount);
                        }
                    } else {
                        ItemStack stackToInsert = stackInBuffer.copy();
                        stackToInsert.setCount(moveCount);
                        int leftoverCount = inventory.insertItem(slot, stackToInsert, false).getCount();
                        if (leftoverCount == moveCount) {
                            continue;
                        }
                        moveCount -= leftoverCount;
                        remaining -= moveCount;
                        itemBufferElement.decreaseStackSize(moveCount);
                        outputItemCounter.modifyStackSize(moveCount);
                        subElement.reduceAmount(moveCount);
                    }

                    if (subElement.getSizeRemaining() <= 0) {
                        subElement.remove();
                        itemBufferElement.removeSubElement();
                        subElement.onUpdate();
                        break;
                    }
                    subElement.onUpdate();
                }
            }
        }
        itemBufferElement.releaseSubElements();
        ci.cancel();
    }
}
