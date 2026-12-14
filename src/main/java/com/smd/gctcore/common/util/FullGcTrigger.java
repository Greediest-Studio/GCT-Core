package com.smd.gctcore.common.util;

import javax.management.MBeanServer;
import javax.management.ObjectName;
import javax.management.openmbean.CompositeData;
import java.lang.management.ManagementFactory;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 触发真正的 Stop-The-World Full GC。
 * <p>
 * 启用 {@code -XX:+ExplicitGCInvokesConcurrent} 或 {@code -XX:+DisableExplicitGC} 时，
 * 通过 HotSpot 的 {@code DiagnosticCommand#gcClassHistogram}（不带 {@code -all}）
 * 强制执行一次 STW Full GC。
 */
public final class FullGcTrigger {

    private static final String DIAGNOSTIC_COMMAND_MBEAN = "com.sun.management:type=DiagnosticCommand";
    private static final String HOTSPOT_DIAGNOSTIC_MBEAN = "com.sun.management:type=HotSpotDiagnostic";
    private static final String[] DCMD_SIGNATURE = new String[]{String[].class.getName()};
    private static final Object[] EMPTY_DCMD_ARGS = new Object[]{new String[0]};
    private static final String[] VM_OPTION_SIGNATURE = new String[]{String.class.getName()};

    private static final AtomicBoolean RUNNING = new AtomicBoolean(false);

    private FullGcTrigger() {
    }

    public static boolean isRunning() {
        return RUNNING.get();
    }

    public static void triggerFullGc() {
        if (!RUNNING.compareAndSet(false, true)) {
            return;
        }
        try {
            if (isExplicitGcBypassingFullGc()) {
                if (!invokeHeapInspectionFullGc()) {
                    System.gc();
                }
            } else {
                System.gc();
            }
        } finally {
            RUNNING.set(false);
        }
    }

    private static boolean isExplicitGcBypassingFullGc() {
        Boolean concurrent = readHotSpotBooleanOption("ExplicitGCInvokesConcurrent");
        Boolean disabled = readHotSpotBooleanOption("DisableExplicitGC");
        if (concurrent != null || disabled != null) {
            return Boolean.TRUE.equals(concurrent) || Boolean.TRUE.equals(disabled);
        }

        List<String> inputArgs = ManagementFactory.getRuntimeMXBean().getInputArguments();
        for (String arg : inputArgs) {
            if ("-XX:+ExplicitGCInvokesConcurrent".equals(arg) || "-XX:+DisableExplicitGC".equals(arg)) {
                return true;
            }
        }
        return false;
    }

    private static Boolean readHotSpotBooleanOption(String optionName) {
        try {
            MBeanServer server = ManagementFactory.getPlatformMBeanServer();
            ObjectName name = new ObjectName(HOTSPOT_DIAGNOSTIC_MBEAN);
            Object result = server.invoke(name, "getVMOption", new Object[]{optionName}, VM_OPTION_SIGNATURE);
            if (result instanceof CompositeData) {
                Object value = ((CompositeData) result).get("value");
                if (value != null) {
                    return Boolean.parseBoolean(String.valueOf(value));
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean invokeHeapInspectionFullGc() {
        try {
            MBeanServer server = ManagementFactory.getPlatformMBeanServer();
            ObjectName name = new ObjectName(DIAGNOSTIC_COMMAND_MBEAN);
            server.invoke(name, "gcClassHistogram", EMPTY_DCMD_ARGS, DCMD_SIGNATURE);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
