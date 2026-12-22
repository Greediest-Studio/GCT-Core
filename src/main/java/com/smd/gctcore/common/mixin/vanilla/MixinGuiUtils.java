package com.smd.gctcore.common.mixin.vanilla;

import com.llamalad7.mixinextras.sugar.Local;
import com.smd.gctcore.client.InventoryTooltipScroll;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.client.config.GuiUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

@Mixin(value = GuiUtils.class, remap = false)
public abstract class MixinGuiUtils {

    // Forge 1.12.2 已完成换行和定位，此时修改 tooltipY 可让背景、文字和后续事件使用相同坐标。
    @ModifyVariable(
            method = "drawHoveringText(Lnet/minecraft/item/ItemStack;Ljava/util/List;IIIIILnet/minecraft/client/gui/FontRenderer;)V",
            at = @At(value = "NEW", target = "net/minecraftforge/client/event/RenderTooltipEvent$Color"),
            index = 13,
            require = 1
    )
    private static int gctcore$scrollInventoryTooltip(int tooltipY, ItemStack stack, List<String> lines,
                                                     int mouseX, int mouseY, int screenWidth, int screenHeight,
                                                     int maxWidth, FontRenderer font, @Local(index = 14) int tooltipHeight) {
        int border = 4;
        return InventoryTooltipScroll.position(stack, mouseX, mouseY, tooltipY, border, screenHeight - tooltipHeight - border);
    }
}
