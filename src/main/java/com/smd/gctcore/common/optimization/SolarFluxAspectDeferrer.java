package com.smd.gctcore.common.optimization;

import com.smd.gctcore.gctcore;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Defers {@code SolarFlux}'s {@code CompatThaumcraft.insertAspect()} from main-thread {@code postInit}
 * to a daemon worker started at {@code FMLLoadCompleteEvent}, after all recipes are finalized and
 * after {@code ThaumicSpeedup}'s aspect thread (if present) completes.
 * <p>
 * Eliminates ~3.5s of synchronous full-recipe Thaumcraft aspect recursion on the main thread and
 * prevents {@code ThaumicSpeedup}'s {@code CommonInternals.objectTags.clear()} from wiping SolarFlux's
 * {@code SOL} aspects on cold boots.
 */
public final class SolarFluxAspectDeferrer {

    private static final AtomicReference<Runnable> PENDING_TASK = new AtomicReference<>();
    private static final ThreadLocal<Boolean> RUNNING_DEFERRED = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private SolarFluxAspectDeferrer() {
    }

    public static boolean isRunningDeferred() {
        return Boolean.TRUE.equals(RUNNING_DEFERRED.get());
    }

    public static void defer(Runnable task) {
        PENDING_TASK.set(task);
    }

    public static void startOnLoadComplete() {
        Runnable task = PENDING_TASK.getAndSet(null);
        if (task == null) {
            return;
        }
        Thread worker = new Thread(() -> {
            waitForThaumicSpeedup();
            RUNNING_DEFERRED.set(Boolean.TRUE);
            try {
                long start = System.currentTimeMillis();
                task.run();
                gctcore.LOGGER.info("[GCTCore-SolarFlux] Finished deferred Thaumcraft aspect registration in {} ms.",
                        System.currentTimeMillis() - start);
            } catch (Throwable t) {
                gctcore.LOGGER.error("[GCTCore-SolarFlux] Failed to register deferred Thaumcraft aspects.", t);
            } finally {
                RUNNING_DEFERRED.remove();
            }
        }, "GCTCore-SolarFluxAspectWorker");
        worker.setDaemon(true);
        worker.start();
    }

    private static void waitForThaumicSpeedup() {
        try {
            Class<?> tsClass = Class.forName("zone.rong.thaumicspeedup.ThaumicSpeedup", false,
                    SolarFluxAspectDeferrer.class.getClassLoader());
            Field threadField = tsClass.getField("aspectsThread");
            Object obj = threadField.get(null);
            if (obj instanceof Thread) {
                Thread aspectsThread = (Thread) obj;
                if (aspectsThread.isAlive()) {
                    aspectsThread.join();
                }
            }
        } catch (ClassNotFoundException | NoSuchFieldException ignored) {
            // ThaumicSpeedup not installed; nothing to wait for.
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Throwable t) {
            gctcore.LOGGER.warn("[GCTCore-SolarFlux] Could not wait for ThaumicSpeedup aspect thread.", t);
        }
    }
}
