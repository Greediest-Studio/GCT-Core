package com.smd.gctcore.common.integration.hooked;

import baubles.api.BaublesApi;
import com.smd.gctcore.misc.ItemRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.items.IItemHandler;

public final class VoidHookIntegration {
    private static final ResourceLocation HOOKED_HOOK = new ResourceLocation("hooked", "hook");
    private static final ThreadLocal<Boolean> RENDERING_VOID_HOOK = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private VoidHookIntegration() {}

    public static boolean isVoidHookActive(EntityPlayer player) {
        if (ItemRegistry.VOID_HOOK == null) return false;
        try {
            IItemHandler baubles = BaublesApi.getBaublesHandler(player);
            for (int slot = 0; slot < baubles.getSlots(); slot++) {
                ItemStack stack = baubles.getStackInSlot(slot);
                Item item = stack.getItem();
                if (item == ItemRegistry.VOID_HOOK) return true;
                if (HOOKED_HOOK.equals(item.getRegistryName())) return false;
            }
        } catch (NoClassDefFoundError ignored) {
            // Hooked requires Baubles; this only protects partial development environments.
        }
        return false;
    }

    public static void beginRender(EntityPlayer player) {
        RENDERING_VOID_HOOK.set(isVoidHookActive(player));
    }

    public static void endRender() {
        RENDERING_VOID_HOOK.remove();
    }

    public static boolean isRenderingVoidHook() {
        return RENDERING_VOID_HOOK.get();
    }
}
