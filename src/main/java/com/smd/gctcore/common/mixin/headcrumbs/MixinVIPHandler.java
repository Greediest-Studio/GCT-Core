package com.smd.gctcore.common.mixin.headcrumbs;

import com.smd.gctcore.gctcore;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;
import java.net.URI;
import java.net.URL;
import java.security.CodeSource;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * {@code VIPHandler.init()} originally calls Guava {@code ClassPath.from(classLoader)} to discover
 * classes under {@code ganymedes01.headcrumbs.entity.vip}, scanning every mod JAR on the classpath
 * (~400ms). Scanning only Headcrumbs' own code source JAR/directory preserves identical VIP loading
 * in &lt;2ms.
 */
@Pseudo
@Mixin(targets = "ganymedes01.headcrumbs.entity.VIPHandler", remap = false)
public abstract class MixinVIPHandler {

    @Unique
    private static final String GCT_VIP_PACKAGE = "ganymedes01.headcrumbs.entity.vip";

    @Unique
    private static final String GCT_VIP_PREFIX = "ganymedes01/headcrumbs/entity/vip/";

    @Inject(method = "init()V", at = @At("HEAD"), cancellable = true, require = 0)
    private static void gctcore$fastInitVipHandlers(CallbackInfo ci) {
        try {
            ClassLoader cl = MixinVIPHandler.class.getClassLoader();
            Class<?> vipHandlerClass = Class.forName("ganymedes01.headcrumbs.entity.VIPHandler", false, cl);
            CodeSource cs = vipHandlerClass.getProtectionDomain().getCodeSource();
            if (cs == null || cs.getLocation() == null) {
                return;
            }

            File sourceFile = gctcore$resolveCodeSourceFile(cs.getLocation());
            if (sourceFile == null || !sourceFile.exists()) {
                return;
            }

            if (sourceFile.isFile()) {
                try (JarFile jar = new JarFile(sourceFile)) {
                    Enumeration<JarEntry> entries = jar.entries();
                    while (entries.hasMoreElements()) {
                        JarEntry entry = entries.nextElement();
                        String name = entry.getName();
                        if (!entry.isDirectory() && name.startsWith(GCT_VIP_PREFIX) && name.endsWith(".class")) {
                            String simple = name.substring(GCT_VIP_PREFIX.length(), name.length() - 6);
                            if (simple.indexOf('/') < 0 && simple.indexOf('$') < 0) {
                                gctcore$instantiateVip(cl, vipHandlerClass, GCT_VIP_PACKAGE + "." + simple);
                            }
                        }
                    }
                }
                ci.cancel();
            } else if (sourceFile.isDirectory()) {
                File pkgDir = new File(sourceFile, GCT_VIP_PREFIX);
                File[] files = pkgDir.listFiles();
                if (files != null) {
                    for (File f : files) {
                        String name = f.getName();
                        if (f.isFile() && name.endsWith(".class") && name.indexOf('$') < 0) {
                            String simple = name.substring(0, name.length() - 6);
                            gctcore$instantiateVip(cl, vipHandlerClass, GCT_VIP_PACKAGE + "." + simple);
                        }
                    }
                }
                ci.cancel();
            }
        } catch (Throwable t) {
            gctcore.LOGGER.warn("[GCTCore] Fast Headcrumbs VIPHandler scan failed, falling back to vanilla ClassPath scan.", t);
        }
    }

    @Unique
    private static File gctcore$resolveCodeSourceFile(URL location) {
        try {
            String protocol = location.getProtocol();
            if ("file".equals(protocol)) {
                return new File(location.toURI());
            }
            if ("jar".equals(protocol)) {
                String spec = location.getPath();
                int bang = spec.indexOf("!/");
                if (bang > 0) {
                    spec = spec.substring(0, bang);
                }
                if (spec.startsWith("file:")) {
                    return new File(URI.create(spec));
                }
                return new File(spec);
            }
        } catch (Throwable ignored) {
            // Fall back to default path
        }
        return null;
    }

    @Unique
    private static void gctcore$instantiateVip(ClassLoader cl, Class<?> vipHandlerClass, String className) throws Exception {
        Class<?> cls = Class.forName(className, true, cl);
        if (cls != vipHandlerClass && vipHandlerClass.isAssignableFrom(cls)) {
            cls.getDeclaredConstructor().newInstance();
        }
    }
}
