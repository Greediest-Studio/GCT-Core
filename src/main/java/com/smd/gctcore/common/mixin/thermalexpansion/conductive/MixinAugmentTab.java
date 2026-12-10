package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import cofh.core.gui.GuiContainerCore;
import cofh.core.gui.container.IAugmentableContainer;
import cofh.core.gui.element.tab.TabAugment;
import cofh.core.gui.element.tab.TabBase;
import net.minecraft.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TabAugment.class, remap = false)
abstract class MixinAugmentTab extends TabBase {
    @Unique private static final int GCTCORE_SLOT_SIZE = 18;

    @Shadow(remap = false) private int numAugments;
    @Shadow(remap = false) private int slotsBorderX1;
    @Shadow(remap = false) private int slotsBorderX2;
    @Shadow(remap = false) private int slotsBorderY1;
    @Shadow(remap = false) private int slotsBorderY2;
    @Shadow(remap = false) IAugmentableContainer myContainer;

    protected MixinAugmentTab(GuiContainerCore gui, int side) {
        super(gui, side);
    }

    @Inject(method = "<init>(Lcofh/core/gui/GuiContainerCore;ILcofh/core/gui/container/IAugmentableContainer;)V",
            at = @At("RETURN"), require = 1)
    private void gctcore$sizeAugmentTab(GuiContainerCore gui, int side, IAugmentableContainer container,
            CallbackInfo ci) {
        if (numAugments <= 9) return;
        slotsBorderX1 = 8;
        slotsBorderX2 = slotsBorderX1 + gctcore$columns() * GCTCORE_SLOT_SIZE + 6;
        slotsBorderY1 = 20;
        slotsBorderY2 = slotsBorderY1 + gctcore$rows() * GCTCORE_SLOT_SIZE + 6;
        maxWidth = Math.max(maxWidth, slotsBorderX2 + sideOffset() + 4);
        maxHeight = slotsBorderY2 + 6;
    }

    @Inject(method = "drawBackground()V", at = @At(value = "INVOKE",
            target = "Lcofh/core/util/helpers/RenderHelper;bindTexture(Lnet/minecraft/util/ResourceLocation;)V",
            shift = At.Shift.AFTER), cancellable = true, require = 1)
    private void gctcore$drawAugmentGrid(CallbackInfo ci) {
        if (numAugments <= 9) return;
        int columns = gctcore$columns();
        for (int index = 0; index < numAugments; index++) {
            gui.drawSizedTexturedModalRect(sideOffset() + slotsBorderX1 + 3
                            + GCTCORE_SLOT_SIZE * (index % columns),
                    slotsBorderY1 + 3 + GCTCORE_SLOT_SIZE * (index / columns), 0, 0,
                    GCTCORE_SLOT_SIZE, GCTCORE_SLOT_SIZE, 96, 32);
        }
        ci.cancel();
    }

    @Inject(method = "setFullyOpen", at = @At("RETURN"), require = 1)
    private void gctcore$positionAugmentSlots(CallbackInfo ci) {
        if (numAugments <= 9) return;
        Slot[] slots = myContainer.getAugmentSlots();
        int columns = gctcore$columns();
        for (int index = 0; index < numAugments; index++) {
            slots[index].xPos = posXOffset() + slotsBorderX1 + 4 + GCTCORE_SLOT_SIZE * (index % columns);
            slots[index].yPos = posY + slotsBorderY1 + 4 + GCTCORE_SLOT_SIZE * (index / columns);
        }
    }

    @Unique
    private int gctcore$columns() {
        return numAugments <= 16 ? 4 : 6;
    }

    @Unique
    private int gctcore$rows() {
        int columns = gctcore$columns();
        return (numAugments + columns - 1) / columns;
    }
}
