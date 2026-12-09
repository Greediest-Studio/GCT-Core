package com.smd.gctcore.common.integration.jei;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** HEI 的 HashCache 只保留到本次加载结束，随后清空并收缩容量。 */
public final class HeiHashCacheHelper {

    private static final Object LOCK = new Object();
    private static final List<WeakReference<Object2IntOpenHashMap<?>>> HASH_CACHES = new ArrayList<>();
    private static volatile boolean cachingActive = false;

    private HeiHashCacheHelper() {
    }

    public static boolean isCachingActive() {
        return cachingActive;
    }

    public static void beginLoad() {
        cachingActive = true;
    }

    public static void endLoad() {
        cachingActive = false;
        clearAndTrimAll();
    }

    public static void registerHashCache(Object2IntOpenHashMap<?> cache) {
        synchronized (LOCK) {
            HASH_CACHES.add(new WeakReference<>(cache));
        }
    }

    private static void clearAndTrimAll() {
        synchronized (LOCK) {
            for (Iterator<WeakReference<Object2IntOpenHashMap<?>>> it = HASH_CACHES.iterator(); it.hasNext(); ) {
                Object2IntOpenHashMap<?> map = it.next().get();
                if (map == null) {
                    it.remove();
                    continue;
                }
                // 新 HEI 的 getHash/put 会并行调用，清理时沿用缓存实例的锁。
                synchronized (map) {
                    map.clear();
                    map.trim();
                }
            }
        }
    }
}
