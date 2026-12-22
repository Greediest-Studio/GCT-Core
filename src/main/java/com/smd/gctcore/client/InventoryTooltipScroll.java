package com.smd.gctcore.client;

import com.smd.gctcore.Tags;
import com.smd.gctcore.common.config.GCTCoreConfig;
import com.smd.gctcore.common.mixin.vanilla.GuiContainerInvoker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public final class InventoryTooltipScroll {

    private static final int PAUSE_MS = 1000;
    private static final double PIXELS_PER_SECOND = 30.0D;

    private static GuiContainer inventory;
    private static Slot slot;
    private static ItemStack stack;
    private static boolean drawn;
    private static int maxOffset;
    private static long startTimeMs;

    private InventoryTooltipScroll() {
    }

    // topY 和 bottomY 分别是提示框上沿、下沿贴合屏幕时的文字起点。
    public static int position(ItemStack item, int mouseX, int mouseY, int originalY, int topY, int bottomY) {
        int overflow = topY - bottomY;
        if (overflow <= 0 || item.isEmpty() || !GCTCoreConfig.tooltipScroll.enabled) {
            return originalY;
        }

        Minecraft mc = Minecraft.getMinecraft();
        GuiScreen screen = mc.currentScreen;
        if (!isPlayerInventory(screen)) {
            return originalY;
        }
        GuiContainer gui = (GuiContainer) screen;
        Slot hovered = gui.getSlotUnderMouse();
        if (!isHovered(mc, gui, hovered, item, mouseX, mouseY)) {
            return originalY;
        }

        long now = Minecraft.getSystemTime();
        if (gui != inventory || hovered != slot || item != stack || overflow != maxOffset) {
            inventory = gui;
            slot = hovered;
            stack = item;
            maxOffset = overflow;
            startTimeMs = now;
        }
        drawn = true;
        return topY - scrollOffset(now - startTimeMs, overflow, GCTCoreConfig.tooltipScroll.sensitivity);
    }

    private static int scrollOffset(long elapsedMs, int overflow, double sensitivity) {
        if (!Double.isFinite(sensitivity) || sensitivity <= 0) {
            sensitivity = 1.0D;
        }

        // 按实际经过的时间循环，顶部和底部的停留时间不随滚动速度变化。
        double scrollMs = overflow * 1000.0D / PIXELS_PER_SECOND / sensitivity;
        double progressMs = elapsedMs % (scrollMs + 2 * PAUSE_MS) - PAUSE_MS;
        if (progressMs <= 0) return 0;
        if (progressMs >= scrollMs) return overflow;
        return (int) (overflow * progressMs / scrollMs);
    }

    private static boolean isPlayerInventory(GuiScreen screen) {
        return screen instanceof GuiInventory || (screen instanceof GuiContainerCreative
                && ((GuiContainerCreative) screen).getSelectedTabIndex() == CreativeTabs.INVENTORY.getIndex());
    }

    private static boolean isHovered(Minecraft mc, GuiContainer gui, Slot hovered, ItemStack item, int x, int y) {
        return mc.player != null && mc.player.inventory.getItemStack().isEmpty()
                && hovered != null && hovered.isEnabled() && hovered.getStack() == item
                && ((GuiContainerInvoker) gui).gctcore$isMouseOverSlot(hovered, x, y);
    }

    @SubscribeEvent
    public static void onDrawScreen(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (!drawn && inventory != null) {
            reset();
        }
        drawn = false;
    }

    @SubscribeEvent
    public static void onGuiOpen(GuiOpenEvent event) {
        reset();
    }

    private static void reset() {
        inventory = null;
        slot = null;
        stack = null;
        drawn = false;
        startTimeMs = 0;
        maxOffset = 0;
    }
}
