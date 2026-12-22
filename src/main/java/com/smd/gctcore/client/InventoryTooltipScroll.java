package com.smd.gctcore.client;

import com.smd.gctcore.Tags;
import com.smd.gctcore.common.config.GCTCoreConfig;
import com.smd.gctcore.common.mixin.vanilla.GuiContainerInvoker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTPrimitive;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public final class InventoryTooltipScroll {

    private static final double WHEEL_NOTCH = 120.0D;
    private static final double PIXELS_PER_NOTCH = 30.0D;
    private static final boolean HAS_LWJGLX = hasLwjglxMouse();
    private static final int MAX_NBT_COMPARE_DEPTH = 4;
    private static final Set<String> VOLATILE_NUMERIC_NBT_KEYS = new HashSet<>(Arrays.asList(
            "Energy", "energy", "StoredEnergy", "storedEnergy", "energyStored",
            "charge", "Charge", "electricity", "internalCurrentPower",
            "mana", "Mana", "currentMana",
            "vis", "Vis",
            "cooldown", "Cooldown",
            "Damage", "damage"
    ));

    private static GuiContainer inventory;
    private static Slot slot;
    private static ItemStack stack;
    private static boolean drawn;
    private static int maxOffset;
    private static double scrollOffset;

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

        if (gui != inventory || hovered != slot || !isSameTrackedItem(item, stack)) {
            inventory = gui;
            slot = hovered;
            scrollOffset = 0.0D;
        }
        stack = item;
        maxOffset = overflow;
        scrollOffset = clamp(scrollOffset, 0.0D, overflow);
        drawn = true;
        return topY - (int) Math.round(scrollOffset);
    }

    public static boolean shouldSuppressMouseTweaksWheel(Slot selectedSlot) {
        if (!GCTCoreConfig.tooltipScroll.enabled || maxOffset <= 0 || selectedSlot == null || selectedSlot != slot) {
            return false;
        }

        Minecraft mc = Minecraft.getMinecraft();
        GuiScreen screen = mc.currentScreen;
        if (screen != inventory || !isPlayerInventory(screen)) {
            return false;
        }

        return mc.player != null && mc.player.inventory.getItemStack().isEmpty()
                && selectedSlot.isEnabled() && isSameTrackedItem(selectedSlot.getStack(), stack);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onMouseInput(GuiScreenEvent.MouseInputEvent.Pre event) {
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0 || !GCTCoreConfig.tooltipScroll.enabled || maxOffset <= 0) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        GuiScreen screen = event.getGui();
        if (screen != inventory || !isPlayerInventory(screen) || mc.displayWidth <= 0 || mc.displayHeight <= 0) {
            return;
        }

        GuiContainer gui = (GuiContainer) screen;
        int mouseX = Mouse.getEventX() * gui.width / mc.displayWidth;
        int mouseY = gui.height - Mouse.getEventY() * gui.height / mc.displayHeight - 1;
        if (mc.player == null || !mc.player.inventory.getItemStack().isEmpty()
                || slot == null || !slot.isEnabled()
                || !isSameTrackedItem(slot.getStack(), stack)
                || !((GuiContainerInvoker) gui).gctcore$isMouseOverSlot(slot, mouseX, mouseY)) {
            return;
        }

        double sensitivity = GCTCoreConfig.tooltipScroll.sensitivity;
        if (!Double.isFinite(sensitivity) || sensitivity <= 0.0D) {
            sensitivity = 1.0D;
        }

        // 滚轮向下（wheel < 0）时增大偏移，使提示框向上移动以查看下方内容。
        scrollOffset = clamp(scrollOffset - wheelNotches(wheel) * PIXELS_PER_NOTCH * sensitivity, 0.0D, maxOffset);
        event.setCanceled(true);
        // 清空 LWJGL 轮询滚轮增量，避免 Mouse Tweaks 等轮询类 mod 在同帧重复消费本次滚轮。
        Mouse.getDWheel();
    }

    @SubscribeEvent
    public static void onKeyboardInput(GuiScreenEvent.KeyboardInputEvent.Pre event) {
        if (inventory == null || event.getGui() != inventory || !Keyboard.getEventKeyState()) {
            return;
        }

        int keyCode = Keyboard.getEventKey();
        if (keyCode == Keyboard.KEY_NONE) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        // keyBindSwapHands 默认上下文为 IN_GAME，GUI 中需直接比对键码以兼容副手交换 mod。
        if (keyCode == mc.gameSettings.keyBindSwapHands.getKeyCode()) {
            reset();
            return;
        }
        for (KeyBinding hotbarKey : mc.gameSettings.keyBindsHotbar) {
            if (hotbarKey.isActiveAndMatches(keyCode)) {
                reset();
                return;
            }
        }
    }

    private static boolean hasLwjglxMouse() {
        try {
            Class.forName("org.lwjglx.input.Mouse", false, InventoryTooltipScroll.class.getClassLoader());
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static double wheelNotches(int wheel) {
        // LWJGL 2 与早期 Cleanroom (lwjglxx <= 1.1.10) 以 ±120 为一格；
        // Cleanroom 新版 lwjglxx (1.1.17+) 移除了 * 120，直接返回 ±1 格数。
        if (HAS_LWJGLX && (Math.abs(wheel) < 120 || wheel % 120 != 0)) {
            return wheel;
        }
        return wheel / WHEEL_NOTCH;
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

    private static boolean isSameTrackedItem(ItemStack a, ItemStack b) {
        if (a == b) {
            return true;
        }
        if (a == null || b == null || a.isEmpty() || b.isEmpty() || a.getItem() != b.getItem()) {
            return false;
        }
        if (!a.isItemStackDamageable() && a.getMetadata() != b.getMetadata()) {
            return false;
        }
        return areTagsEquivalentIgnoringVolatile(a.getTagCompound(), b.getTagCompound(), 0);
    }

    private static boolean areTagsEquivalentIgnoringVolatile(NBTTagCompound a, NBTTagCompound b, int depth) {
        if (a == b) {
            return true;
        }
        if (a == null) {
            return hasOnlyVolatileNumericKeys(b);
        }
        if (b == null) {
            return hasOnlyVolatileNumericKeys(a);
        }

        int matchedInB = 0;
        for (String key : a.getKeySet()) {
            NBTBase valA = a.getTag(key);
            NBTBase valB = b.getTag(key);
            if (valB != null) {
                matchedInB++;
            }
            if (isVolatileNumericKey(key, valA, valB)) {
                continue;
            }
            if (valB == null || !areNbtValuesEquivalent(valA, valB, depth)) {
                return false;
            }
        }

        if (matchedInB == b.getSize()) {
            return true;
        }

        for (String key : b.getKeySet()) {
            if (!a.hasKey(key) && !isVolatileNumericKey(key, null, b.getTag(key))) {
                return false;
            }
        }
        return true;
    }

    private static boolean areNbtValuesEquivalent(NBTBase a, NBTBase b, int depth) {
        if (a == b) {
            return true;
        }
        if (depth < MAX_NBT_COMPARE_DEPTH && a instanceof NBTTagCompound && b instanceof NBTTagCompound) {
            return areTagsEquivalentIgnoringVolatile((NBTTagCompound) a, (NBTTagCompound) b, depth + 1);
        }
        return a.equals(b);
    }

    private static boolean isVolatileNumericKey(String key, NBTBase a, NBTBase b) {
        return VOLATILE_NUMERIC_NBT_KEYS.contains(key)
                && (a == null || a instanceof NBTPrimitive)
                && (b == null || b instanceof NBTPrimitive);
    }

    private static boolean hasOnlyVolatileNumericKeys(NBTTagCompound tag) {
        for (String key : tag.getKeySet()) {
            if (!isVolatileNumericKey(key, tag.getTag(key), null)) {
                return false;
            }
        }
        return true;
    }

    private static double clamp(double value, double min, double max) {
        if (value < min) {
            return min;
        }
        return Math.min(value, max);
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
        maxOffset = 0;
        scrollOffset = 0.0D;
    }
}
