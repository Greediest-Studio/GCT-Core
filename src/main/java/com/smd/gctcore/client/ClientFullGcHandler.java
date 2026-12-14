package com.smd.gctcore.client;

import com.smd.gctcore.common.items.FullGcItem;
import com.smd.gctcore.common.util.FullGcTrigger;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

@SideOnly(Side.CLIENT)
public final class ClientFullGcHandler {

    private static final long COOLDOWN_NANOS = TimeUnit.SECONDS.toNanos(FullGcItem.COOLDOWN_SECONDS);
    private static final long COOLDOWN_GUARD_NANOS = COOLDOWN_NANOS - TimeUnit.MILLISECONDS.toNanos(150L);

    private static final AtomicLong LAST_TRIGGER_NANOS = new AtomicLong(0L);

    private ClientFullGcHandler() {
    }

    public static void trigger(EntityPlayer player, Item item) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.player == null || player != mc.player || FullGcTrigger.isRunning()) {
            return;
        }

        long now = System.nanoTime();
        long previous = LAST_TRIGGER_NANOS.get();
        if (previous != 0L) {
            long elapsed = now - previous;
            if (elapsed >= 0L && elapsed < COOLDOWN_GUARD_NANOS) {
                long remainingNanos = COOLDOWN_NANOS - elapsed;
                int remainingTicks = (int) Math.max(1L, (remainingNanos * 20L) / 1_000_000_000L);
                player.getCooldownTracker().setCooldown(item, remainingTicks);
                return;
            }
        }

        if (!LAST_TRIGGER_NANOS.compareAndSet(previous, now)) {
            return;
        }

        Thread worker = new Thread(FullGcTrigger::triggerFullGc, "GCTCore-FullGC");
        worker.setDaemon(true);
        worker.start();
    }
}
