package com.smd.gctcore.common.optimization;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 匠魂工具注册表与部件材料查询的版本号协调器。
 * 每次 {@code TinkerRegistry.registerTool} 或底层 {@code tools} 集合大小发生变化时递增版本，
 * 使各 {@code ToolPart} 实例自动重建其关联的 {@code PartMaterialType} 轻量数组。
 */
public final class TinkerToolPartCache {
    private static final AtomicInteger VERSION = new AtomicInteger(1);
    private static volatile int lastObservedSize = -1;

    private TinkerToolPartCache() {
    }

    public static int getVersion() {
        return VERSION.get();
    }

    public static void invalidate() {
        lastObservedSize = -1;
        VERSION.incrementAndGet();
    }

    public static void syncSize(int currentSize) {
        if (lastObservedSize != currentSize) {
            lastObservedSize = currentSize;
            VERSION.incrementAndGet();
        }
    }
}
