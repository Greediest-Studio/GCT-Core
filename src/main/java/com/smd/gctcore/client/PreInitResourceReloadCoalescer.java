package com.smd.gctcore.client;

import com.smd.gctcore.gctcore;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.resource.IResourceType;
import net.minecraftforge.fml.client.FMLClientHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * 合并 PreInit 阶段触发的多次 Minecraft / FML 资源包重载请求，
 * 在 {@code Loader.preinitializeMods()} 结束前统一执行一次，减少重复的语言、音效与 Patchouli 全书重刷。
 */
public final class PreInitResourceReloadCoalescer {

    private static boolean active;
    private static boolean pendingFullReload;
    private static int deferredCount;
    private static final List<Predicate<IResourceType>> PENDING_SELECTIVE = new ArrayList<>();
    private static final List<Runnable> FALLBACK_RELOAD_CALLBACKS = new ArrayList<>();

    private PreInitResourceReloadCoalescer() {
    }

    public static boolean isPreInitActive() {
        if (!active) {
            return false;
        }
        Minecraft mc = Minecraft.getMinecraft();
        return mc != null && mc.isCallingFromMinecraftThread();
    }

    public static void registerFallbackReloadCallback(Runnable callback) {
        if (callback != null && !pendingFullReload && isPreInitActive()) {
            FALLBACK_RELOAD_CALLBACKS.add(callback);
        }
    }

    public static void beginPreInit() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || !mc.isCallingFromMinecraftThread()) {
            return;
        }
        active = true;
        pendingFullReload = false;
        deferredCount = 0;
        PENDING_SELECTIVE.clear();
        FALLBACK_RELOAD_CALLBACKS.clear();
    }

    public static boolean deferFullReload() {
        if (!active) {
            return false;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || !mc.isCallingFromMinecraftThread()) {
            return false;
        }
        // A full reload already runs the listeners; no selective filters or fallback work is needed.
        pendingFullReload = true;
        PENDING_SELECTIVE.clear();
        FALLBACK_RELOAD_CALLBACKS.clear();
        deferredCount++;
        return true;
    }

    public static boolean deferSelectiveReload(Predicate<IResourceType> filter) {
        if (!active || filter == null) {
            return false;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || !mc.isCallingFromMinecraftThread()) {
            return false;
        }
        if (!pendingFullReload) {
            boolean seen = false;
            for (Predicate<IResourceType> existing : PENDING_SELECTIVE) {
                if (existing == filter) {
                    seen = true;
                    break;
                }
            }
            if (!seen) PENDING_SELECTIVE.add(filter);
        }
        deferredCount++;
        return true;
    }

    public static void endPreInitAndFlush() {
        if (!active) {
            return;
        }
        boolean full = pendingFullReload;
        int count = deferredCount;
        List<Predicate<IResourceType>> selective = PENDING_SELECTIVE.isEmpty()
                ? null
                : new ArrayList<>(PENDING_SELECTIVE);
        List<Runnable> fallbacks = FALLBACK_RELOAD_CALLBACKS.isEmpty()
                ? null
                : new ArrayList<>(FALLBACK_RELOAD_CALLBACKS);
        active = false;
        pendingFullReload = false;
        deferredCount = 0;
        PENDING_SELECTIVE.clear();
        FALLBACK_RELOAD_CALLBACKS.clear();

        if (full) {
            gctcore.LOGGER.info("[GCTCore-PreInitReload] Coalesced {} PreInit resource reload call(s) into 1 full reload.", count);
            Minecraft.getMinecraft().refreshResources();
        } else {
            if (selective != null) {
                gctcore.LOGGER.info("[GCTCore-PreInitReload] Coalesced {} PreInit selective resource reload call(s) into 1.", count);
                Predicate<IResourceType> combined = type -> {
                    for (int i = 0, size = selective.size(); i < size; i++) {
                        if (selective.get(i).test(type)) {
                            return true;
                        }
                    }
                    return false;
                };
                FMLClientHandler.instance().refreshResources(combined);
            }
            if (fallbacks != null) {
                for (int i = 0, size = fallbacks.size(); i < size; i++) {
                    fallbacks.get(i).run();
                }
            }
        }
    }
}
