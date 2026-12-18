package com.smd.gctcore.common.optimization;

import java.io.Flushable;
import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Tracks buffered {@code ZenUtilsFileLogger} writers via weak references so they can be flushed
 * after script loading phases and on JVM shutdown without flushing on every single log line.
 */
public final class ZenUtilsLogFlushRegistry {

    private static final List<WeakReference<Flushable>> TARGETS = new CopyOnWriteArrayList<>();

    static {
        try {
            Runtime.getRuntime().addShutdownHook(new Thread(ZenUtilsLogFlushRegistry::flushAll, "GCTCore-ZenUtilsLogFlush"));
        } catch (Throwable ignored) {
            // Shutdown hook registration failed (e.g. JVM already shutting down).
        }
    }

    private ZenUtilsLogFlushRegistry() {
    }

    public static void register(Flushable target) {
        if (target == null) {
            return;
        }
        for (WeakReference<Flushable> ref : TARGETS) {
            if (ref.get() == target) {
                return;
            }
        }
        TARGETS.add(new WeakReference<>(target));
    }

    public static void flushAll() {
        Iterator<WeakReference<Flushable>> it = TARGETS.iterator();
        while (it.hasNext()) {
            WeakReference<Flushable> ref = it.next();
            Flushable f = ref.get();
            if (f == null) {
                TARGETS.remove(ref);
                continue;
            }
            try {
                f.flush();
            } catch (Throwable ignored) {
                // Ignore IO errors on shutdown/flush.
            }
        }
    }
}
