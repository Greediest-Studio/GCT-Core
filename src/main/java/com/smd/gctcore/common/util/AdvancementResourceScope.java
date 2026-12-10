package com.smd.gctcore.common.util;

import net.minecraft.advancements.Advancement;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.ForgeHooks;
import org.apache.commons.io.IOUtils;

import java.io.Closeable;
import java.io.IOException;
import java.net.URI;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.spi.FileSystemProvider;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 每次进度/配方批量重载共享只读 JAR 文件系统；仍重新解析条件工厂、JSON、配方和进度，结束后统一关闭。
 * 同时通过 {@code accessMode=readOnly} 打开 ZipFileSystem，避免 JDK 23+ 在 Windows 上调用
 * {@code Files.isWritable -> WindowsFileStore.create -> GetVolumePathName0}。
 */
public final class AdvancementResourceScope {
    private static final ThreadLocal<AdvancementResourceScope> CURRENT = new ThreadLocal<>();
    private static final Map<String, String> READ_ONLY_ENV = Collections.singletonMap("accessMode", "readOnly");
    private static final FileSystemProvider ZIP_PROVIDER = findZipProvider();

    private final AdvancementResourceScope previous;
    private final Map<Path, FileSystem> archives = new HashMap<>();
    private final Set<Closeable> retained = new HashSet<>();

    private AdvancementResourceScope(AdvancementResourceScope previous) {
        this.previous = previous;
    }

    private static FileSystemProvider findZipProvider() {
        for (FileSystemProvider provider : FileSystemProvider.installedProviders()) {
            if ("jar".equalsIgnoreCase(provider.getScheme())) {
                return provider;
            }
        }
        return null;
    }

    public static void push() {
        CURRENT.set(new AdvancementResourceScope(CURRENT.get()));
    }

    public static void pop() {
        AdvancementResourceScope scope = CURRENT.get();
        if (scope == null) {
            return;
        }
        try {
            for (FileSystem archive : scope.archives.values()) {
                IOUtils.closeQuietly(archive);
            }
        } finally {
            if (scope.previous == null) {
                CURRENT.remove();
            } else {
                CURRENT.set(scope.previous);
            }
        }
    }

    public static boolean load(Map<ResourceLocation, Advancement.Builder> advancements) {
        push();
        try {
            return ForgeHooks.loadAdvancements(advancements);
        } finally {
            pop();
        }
    }

    public static FileSystem openReadOnly(Path path, ClassLoader loader) throws IOException {
        if (ZIP_PROVIDER != null) {
            try {
                return ZIP_PROVIDER.newFileSystem(path, READ_ONLY_ENV);
            } catch (UnsupportedOperationException | IllegalArgumentException ignored) {
                // Fall back to standard FileSystems lookup for non-zip providers or incompatible env.
            }
        }
        return FileSystems.newFileSystem(path, loader);
    }

    public static FileSystem openReadOnly(URI uri, Map<String, ?> env) throws IOException {
        if (env == null || env.isEmpty()) {
            return FileSystems.newFileSystem(uri, READ_ONLY_ENV);
        }
        if (env.containsKey("accessMode") || "true".equalsIgnoreCase(String.valueOf(env.get("create")))) {
            return FileSystems.newFileSystem(uri, env);
        }
        Map<String, Object> readOnlyEnv = new HashMap<>(env);
        readOnlyEnv.put("accessMode", "readOnly");
        return FileSystems.newFileSystem(uri, readOnlyEnv);
    }

    public static FileSystem open(Path path, ClassLoader loader) throws IOException {
        AdvancementResourceScope scope = CURRENT.get();
        if (scope == null) {
            return openReadOnly(path, loader);
        }
        Path key = path.toAbsolutePath().normalize();
        FileSystem archive = scope.archives.get(key);
        if (archive == null) {
            archive = openReadOnly(path, loader);
            scope.archives.put(key, archive);
            scope.retained.add(archive);
        }
        return archive;
    }

    public static void close(Closeable resource) {
        AdvancementResourceScope scope = CURRENT.get();
        if (scope == null || !scope.retained.contains(resource)) {
            IOUtils.closeQuietly(resource);
        }
    }
}
