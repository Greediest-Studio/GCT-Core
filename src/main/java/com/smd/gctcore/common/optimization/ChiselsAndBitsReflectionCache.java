package com.smd.gctcore.common.optimization;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 为 Chisels & Bits 的 {@code BlockBitInfo.getDeclaringClass} 提供类级声明方法缓存，
 * 避免对每个方块反复通过 {@code Class.getDeclaredMethod} 逐级抛 {@code NoSuchMethodException}。
 * 若某个类的 {@code getDeclaredMethods()} 触发 {@code NoClassDefFoundError}/{@code LinkageError}
 * （例如存在缺失可选依赖签名的无关方法），则标记回退，让原始逻辑按原语义处理并输出日志。
 */
public final class ChiselsAndBitsReflectionCache {

    private static final Set<MethodSig> FALLBACK_SENTINEL = Collections.singleton(new MethodSig("<fallback>", new Class<?>[0]));
    private static final Class<?> FALLBACK_CLASS_SENTINEL = FallbackMarker.class;

    private static final ConcurrentHashMap<Class<?>, Set<MethodSig>> DECLARED_METHODS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<LookupKey, Class<?>> RESOLVED_DECLARING_CLASS = new ConcurrentHashMap<>();

    private ChiselsAndBitsReflectionCache() {
    }

    /**
     * 查找 {@code blkClass} 继承链上声明指定方法的类。
     *
     * @return 声明该方法的类；若遇到需要回退到原始实现的异常情况则返回 {@code null}，由调用方继续执行原逻辑。
     */
    public static Class<?> resolveDeclaringClassOrFallback(Class<?> blkClass, String methodName, Class<?>[] args) {
        if (blkClass == null || methodName == null) {
            return null;
        }
        Class<?>[] safeArgs = args == null ? new Class<?>[0] : args;
        LookupKey key = new LookupKey(blkClass, methodName, safeArgs);
        Class<?> cached = RESOLVED_DECLARING_CLASS.get(key);
        if (cached != null) {
            return cached == FALLBACK_CLASS_SENTINEL ? null : cached;
        }

        MethodSig targetSig = new MethodSig(methodName, safeArgs);
        Class<?> current = blkClass;
        while (current != null) {
            Set<MethodSig> declared = getDeclaredSignatures(current);
            if (declared == FALLBACK_SENTINEL) {
                RESOLVED_DECLARING_CLASS.putIfAbsent(key, FALLBACK_CLASS_SENTINEL);
                return null;
            }
            if (declared.contains(targetSig)) {
                RESOLVED_DECLARING_CLASS.putIfAbsent(key, current);
                return current;
            }
            current = current.getSuperclass();
        }
        RESOLVED_DECLARING_CLASS.putIfAbsent(key, FALLBACK_CLASS_SENTINEL);
        return null;
    }

    private static Set<MethodSig> getDeclaredSignatures(Class<?> clazz) {
        Set<MethodSig> cached = DECLARED_METHODS.get(clazz);
        if (cached != null) {
            return cached;
        }
        Set<MethodSig> computed;
        try {
            Method[] methods = clazz.getDeclaredMethods();
            if (methods.length == 0) {
                computed = Collections.emptySet();
            } else {
                Set<MethodSig> set = new HashSet<>(methods.length * 2);
                for (int i = 0; i < methods.length; i++) {
                    Method m = methods[i];
                    set.add(new MethodSig(m.getName(), m.getParameterTypes()));
                }
                computed = set;
            }
        } catch (Throwable ignored) {
            // Preserve exact original NoClassDefFoundError / SecurityException handling in BlockBitInfo.
            computed = FALLBACK_SENTINEL;
        }
        Set<MethodSig> prev = DECLARED_METHODS.putIfAbsent(clazz, computed);
        return prev != null ? prev : computed;
    }

    private static final class FallbackMarker {
    }

    private static final class MethodSig {
        final String name;
        final Class<?>[] params;
        final int hash;

        MethodSig(String name, Class<?>[] params) {
            this.name = name;
            this.params = params;
            this.hash = 31 * name.hashCode() + Arrays.hashCode(params);
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof MethodSig)) {
                return false;
            }
            MethodSig other = (MethodSig) obj;
            return hash == other.hash && name.equals(other.name) && Arrays.equals(params, other.params);
        }
    }

    private static final class LookupKey {
        final Class<?> clazz;
        final String name;
        final Class<?>[] params;
        final int hash;

        LookupKey(Class<?> clazz, String name, Class<?>[] params) {
            this.clazz = clazz;
            this.name = name;
            this.params = params;
            int h = clazz.hashCode();
            h = 31 * h + name.hashCode();
            h = 31 * h + Arrays.hashCode(params);
            this.hash = h;
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof LookupKey)) {
                return false;
            }
            LookupKey other = (LookupKey) obj;
            return hash == other.hash && clazz == other.clazz && name.equals(other.name)
                    && Arrays.equals(params, other.params);
        }
    }
}
