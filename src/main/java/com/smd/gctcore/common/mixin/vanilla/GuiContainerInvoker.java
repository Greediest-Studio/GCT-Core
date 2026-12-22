package com.smd.gctcore.common.mixin.vanilla;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GuiContainer.class)
public interface GuiContainerInvoker {

    @Invoker("isMouseOverSlot")
    boolean gctcore$isMouseOverSlot(Slot slot, int mouseX, int mouseY);
}
