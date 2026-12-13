package com.smd.gctcore.common.util;

import com.smd.gctcore.common.config.GCTMixinConfig;
import com.smd.gctcore.gctcore;
import net.minecraft.advancements.Advancement;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.ForgeHooks;
import org.apache.commons.io.IOUtils;

import java.io.Closeable;
import java.io.IOException;
import java.net.URI;
import java.nio.file.FileStore;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.Paths;
import java.nio.file.WatchService;
import java.nio.file.attribute.UserPrincipalLookupService;
import java.nio.file.spi.FileSystemProvider;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 每次进度/配方批量重载共享只读 JAR 文件系统；仍重新解析条件工厂、JSON、配方和进度，结束后统一关闭。
 * 同时通过 {@code accessMode=readOnly} 打开 ZipFileSystem，避免 JDK 23+ 在 Windows 上调用
 * {@code Files.isWritable -> WindowsFileStore.create -> GetVolumePathName0}。
 *
 * 启动期间（直至 {@code FMLLoadCompleteEvent}）额外维护按归一化 JAR 路径复用的全局只读池，
 * 使 ZenUtils、CodeChickenLib、RecurrentComplex 与 Forge CraftingHelper 共享同一批已打开的
 * 只读 ZipFileSystem，避免对 500+ 模组 JAR 反复挂载/解析中央目录/卸载，启动完成后统一关闭释放句柄。
 */
public final class AdvancementResourceScope {
    private static final ThreadLocal<AdvancementResourceScope> CURRENT = new ThreadLocal<>();
    private static final Map<String, String> READ_ONLY_ENV = Collections.singletonMap("accessMode", "readOnly");
    private static final FileSystemProvider ZIP_PROVIDER = findZipProvider();

    private static final ConcurrentHashMap<Path, FileSystem> STARTUP_POOL = new ConcurrentHashMap<>();
    private static final Set<FileSystem> STARTUP_POOL_FS = Collections.newSetFromMap(new ConcurrentHashMap<FileSystem, Boolean>());
    private static final Object STARTUP_POOL_LOCK = new Object();
    private static final AtomicInteger STARTUP_POOL_HITS = new AtomicInteger();
    private static volatile boolean startupPoolActive = true;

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
                if (!isPooled(archive)) {
                    IOUtils.closeQuietly(archive);
                }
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

    public static boolean isPooled(Object resource) {
        if (resource instanceof SharedReadOnlyFileSystem) {
            return true;
        }
        return resource instanceof FileSystem && STARTUP_POOL_FS.contains(resource);
    }

    public static void closeStartupPool() {
        List<FileSystem> toClose;
        int hits;
        synchronized (STARTUP_POOL_LOCK) {
            if (!startupPoolActive && STARTUP_POOL.isEmpty()) {
                return;
            }
            startupPoolActive = false;
            toClose = new ArrayList<>(STARTUP_POOL.values());
            STARTUP_POOL.clear();
            STARTUP_POOL_FS.clear();
            hits = STARTUP_POOL_HITS.getAndSet(0);
        }
        for (FileSystem fs : toClose) {
            IOUtils.closeQuietly(fs);
        }
        if (!toClose.isEmpty()) {
            gctcore.LOGGER.info("[GCTCore-ZipPool] Closed {} pooled read-only JAR FileSystems ({} reuse hits during startup).",
                    toClose.size(), hits);
        }
    }

    private static FileSystem openRawReadOnly(Path path, ClassLoader loader) throws IOException {
        if (ZIP_PROVIDER != null) {
            try {
                return ZIP_PROVIDER.newFileSystem(path, READ_ONLY_ENV);
            } catch (UnsupportedOperationException | IllegalArgumentException ignored) {
                // Fall back to standard FileSystems lookup for non-zip providers or incompatible env.
            }
        }
        return FileSystems.newFileSystem(path, loader);
    }

    private static FileSystem getOrCreatePooled(Path path, ClassLoader loader) throws IOException {
        Path key = path.toAbsolutePath().normalize();
        FileSystem existing = STARTUP_POOL.get(key);
        if (existing != null && existing.isOpen()) {
            STARTUP_POOL_HITS.incrementAndGet();
            return existing;
        }
        synchronized (STARTUP_POOL_LOCK) {
            if (!startupPoolActive) {
                return null;
            }
            existing = STARTUP_POOL.get(key);
            if (existing != null && existing.isOpen()) {
                STARTUP_POOL_HITS.incrementAndGet();
                return existing;
            }
            if (existing != null) {
                STARTUP_POOL.remove(key, existing);
                STARTUP_POOL_FS.remove(existing);
            }
            FileSystem created = openRawReadOnly(key, loader);
            STARTUP_POOL.put(key, created);
            STARTUP_POOL_FS.add(created);
            return created;
        }
    }

    private static Path tryExtractJarFilePath(URI uri) {
        if (uri == null || !"jar".equalsIgnoreCase(uri.getScheme())) {
            return null;
        }
        String raw = uri.getRawSchemeSpecificPart();
        if (raw == null || !raw.startsWith("file:")) {
            return null;
        }
        int bang = raw.indexOf("!/");
        String filePart = bang >= 0 ? raw.substring(0, bang) : raw;
        try {
            return Paths.get(URI.create(filePart)).toAbsolutePath().normalize();
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    public static FileSystem getFileSystemOrPooled(URI uri) {
        if (startupPoolActive && GCTMixinConfig.enableReadOnlyZipFileSystem) {
            Path jarPath = tryExtractJarFilePath(uri);
            if (jarPath != null) {
                FileSystem existing = STARTUP_POOL.get(jarPath);
                if (existing != null && existing.isOpen()) {
                    STARTUP_POOL_HITS.incrementAndGet();
                    return new SharedReadOnlyFileSystem(existing);
                }
            }
        }
        return FileSystems.getFileSystem(uri);
    }

    public static FileSystem openReadOnly(Path path, ClassLoader loader) throws IOException {
        if (startupPoolActive && GCTMixinConfig.enableReadOnlyZipFileSystem && path != null) {
            FileSystem pooled = getOrCreatePooled(path, loader);
            if (pooled != null) {
                return new SharedReadOnlyFileSystem(pooled);
            }
        }
        return openRawReadOnly(path, loader);
    }

    public static FileSystem openReadOnly(URI uri, Map<String, ?> env) throws IOException {
        boolean isWriteOrCreate = env != null && ("true".equalsIgnoreCase(String.valueOf(env.get("create")))
                || (env.containsKey("accessMode") && !"readOnly".equals(String.valueOf(env.get("accessMode")))));
        if (!isWriteOrCreate && startupPoolActive && GCTMixinConfig.enableReadOnlyZipFileSystem) {
            Path jarPath = tryExtractJarFilePath(uri);
            if (jarPath != null) {
                FileSystem pooled = getOrCreatePooled(jarPath, null);
                if (pooled != null) {
                    return new SharedReadOnlyFileSystem(pooled);
                }
            }
        }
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
        if (startupPoolActive && GCTMixinConfig.enableReadOnlyZipFileSystem && path != null) {
            FileSystem pooled = getOrCreatePooled(path, loader);
            if (pooled != null) {
                return pooled;
            }
        }
        AdvancementResourceScope scope = CURRENT.get();
        if (scope == null) {
            return openRawReadOnly(path, loader);
        }
        Path key = path.toAbsolutePath().normalize();
        FileSystem archive = scope.archives.get(key);
        if (archive == null) {
            archive = openRawReadOnly(path, loader);
            scope.archives.put(key, archive);
            scope.retained.add(archive);
        }
        return archive;
    }

    public static void close(Closeable resource) {
        if (resource == null || isPooled(resource)) {
            return;
        }
        AdvancementResourceScope scope = CURRENT.get();
        if (scope == null || !scope.retained.contains(resource)) {
            IOUtils.closeQuietly(resource);
        }
    }

    public static void closeFileSystem(FileSystem fs) throws IOException {
        if (fs == null || isPooled(fs)) {
            return;
        }
        fs.close();
    }

    /**
     * 共享只读 FileSystem 包装器：除 {@link #close()} 为空操作外完全委托给底层池化 ZipFileSystem，
     * 防止调用方（ZenUtils / CodeChickenLib 等）在单次扫描后提前关闭共享句柄。
     */
    private static final class SharedReadOnlyFileSystem extends FileSystem {
        private final FileSystem delegate;

        SharedReadOnlyFileSystem(FileSystem delegate) {
            this.delegate = delegate;
        }

        @Override
        public FileSystemProvider provider() {
            return delegate.provider();
        }

        @Override
        public void close() {
            // Managed by AdvancementResourceScope startup pool; closed on FMLLoadCompleteEvent.
        }

        @Override
        public boolean isOpen() {
            return delegate.isOpen();
        }

        @Override
        public boolean isReadOnly() {
            return true;
        }

        @Override
        public String getSeparator() {
            return delegate.getSeparator();
        }

        @Override
        public Iterable<Path> getRootDirectories() {
            return delegate.getRootDirectories();
        }

        @Override
        public Iterable<FileStore> getFileStores() {
            return delegate.getFileStores();
        }

        @Override
        public Set<String> supportedFileAttributeViews() {
            return delegate.supportedFileAttributeViews();
        }

        @Override
        public Path getPath(String first, String... more) {
            return delegate.getPath(first, more);
        }

        @Override
        public PathMatcher getPathMatcher(String syntaxAndPattern) {
            return delegate.getPathMatcher(syntaxAndPattern);
        }

        @Override
        public UserPrincipalLookupService getUserPrincipalLookupService() {
            return delegate.getUserPrincipalLookupService();
        }

        @Override
        public WatchService newWatchService() throws IOException {
            return delegate.newWatchService();
        }
    }
}
