package com.smd.gctcore.client;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 为目录型资源包（B.A.S.E {@code DirectoryResourcePack}、ResourceLoader {@code NormalResourceLoader} /
 * {@code OverridingResourceLoader}）提供按资源重载代际失效的内存路径索引，
 * 将数万次缺失资源的 Windows {@code File.exists() / File.isFile()} 系统调用降为 O(1) 哈希查询。
 */
public final class DirectoryResourcePackIndex {

    private static final boolean CASE_INSENSITIVE_FS =
            File.separatorChar == '\\' || new File("a").equals(new File("A"));

    private static final AtomicInteger GENERATION = new AtomicInteger(1);
    private static final ConcurrentHashMap<Path, DirectorySnapshot> SNAPSHOTS = new ConcurrentHashMap<>();

    private DirectoryResourcePackIndex() {
    }

    public static void invalidateAll() {
        GENERATION.incrementAndGet();
        SNAPSHOTS.clear();
    }

    /**
     * 等价于 {@code new File(rootDir, relativePath).exists()}（文件或目录均匹配）。
     */
    public static boolean existsAny(File rootDir, String relativePath) {
        if (rootDir == null || relativePath == null) {
            return false;
        }
        String key = normalizeRelativePath(relativePath);
        if (key == null) {
            return new File(rootDir, relativePath).exists();
        }
        DirectorySnapshot snapshot = getSnapshot(rootDir);
        if (key.isEmpty()) {
            return snapshot.rootExists;
        }
        return snapshot.allEntries.contains(key)
                || (snapshot.needsFileLookup(key) && new File(rootDir, relativePath).exists());
    }

    /**
     * 等价于 {@code new File(new File(rootDir, domain), path).isFile()}（仅常规文件匹配）。
     */
    public static boolean existsFile(File rootDir, String domain, String path) {
        if (rootDir == null || domain == null || path == null) {
            return false;
        }
        String key = normalizeRelativePath(domain + "/" + path);
        if (key == null) {
            return new File(new File(rootDir, domain), path).isFile();
        }
        if (key.isEmpty()) {
            return false;
        }
        DirectorySnapshot snapshot = getSnapshot(rootDir);
        return snapshot.regularFiles.contains(key)
                || (snapshot.needsFileLookup(key) && new File(new File(rootDir, domain), path).isFile());
    }

    private static DirectorySnapshot getSnapshot(File rootDir) {
        int gen = GENERATION.get();
        Path rootPath = rootDir.toPath().toAbsolutePath().normalize();
        DirectorySnapshot existing = SNAPSHOTS.get(rootPath);
        if (existing != null && existing.generation == gen) {
            return existing;
        }
        DirectorySnapshot built = scanDirectory(rootPath, gen);
        DirectorySnapshot raced = SNAPSHOTS.putIfAbsent(rootPath, built);
        if (raced != null && raced.generation == gen) {
            return raced;
        }
        SNAPSHOTS.put(rootPath, built);
        return built;
    }

    private static DirectorySnapshot scanDirectory(final Path rootPath, int gen) {
        if (!Files.isDirectory(rootPath)) {
            return new DirectorySnapshot(gen, Files.exists(rootPath), Collections.emptySet(), Collections.emptySet(), Collections.emptySet());
        }
        final Set<String> files = new HashSet<>();
        final Set<String> all = new HashSet<>();
        final Set<String> unindexed = new HashSet<>();
        try {
            Files.walkFileTree(rootPath, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                    if (!dir.equals(rootPath)) {
                        String rel = toIndexKey(rootPath, dir);
                        if (rel != null && !rel.isEmpty()) {
                            all.add(rel);
                        }
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    String rel = toIndexKey(rootPath, file);
                    if (attrs.isRegularFile()) {
                        all.add(rel);
                        files.add(rel);
                    } else {
                        // 不递归跟随链接，链接本身和子路径按原资源包的方式查询。
                        unindexed.add(rel);
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(Path file, IOException exc) {
                    unindexed.add(toIndexKey(rootPath, file));
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException ignored) {
            unindexed.add("");
        }
        return new DirectorySnapshot(gen, true, files, all, unindexed);
    }

    private static String toIndexKey(Path rootPath, Path target) {
        Path rel = rootPath.relativize(target);
        String raw = rel.toString().replace('\\', '/');
        return CASE_INSENSITIVE_FS ? raw.toLowerCase(Locale.ROOT) : raw;
    }

    /**
     * 归一化相对路径；若包含父目录跳转 {@code ..} 或当前目录段 {@code .} 则返回 {@code null} 走原始文件系统判断。
     */
    private static String normalizeRelativePath(String path) {
        int len = path.length();
        StringBuilder sb = new StringBuilder(len);
        boolean prevSlash = true;
        for (int i = 0; i < len; i++) {
            char c = path.charAt(i);
            if (c == '\\' || c == '/') {
                if (!prevSlash) {
                    sb.append('/');
                    prevSlash = true;
                }
            } else {
                if (c == '.' && prevSlash) {
                    if (i + 1 == len || path.charAt(i + 1) == '/' || path.charAt(i + 1) == '\\' || path.charAt(i + 1) == '.') {
                        return null;
                    }
                }
                sb.append(CASE_INSENSITIVE_FS ? Character.toLowerCase(c) : c);
                prevSlash = false;
            }
        }
        int outLen = sb.length();
        if (outLen > 0 && sb.charAt(outLen - 1) == '/') {
            sb.setLength(outLen - 1);
        }
        return sb.toString();
    }

    private static final class DirectorySnapshot {
        final int generation;
        final boolean rootExists;
        final Set<String> regularFiles;
        final Set<String> allEntries;
        final Set<String> unindexed;

        DirectorySnapshot(int generation, boolean rootExists, Set<String> regularFiles, Set<String> allEntries,
                          Set<String> unindexed) {
            this.generation = generation;
            this.rootExists = rootExists;
            this.regularFiles = regularFiles;
            this.allEntries = allEntries;
            this.unindexed = unindexed;
        }

        boolean needsFileLookup(String key) {
            if (unindexed.isEmpty()) {
                return false;
            }
            if (unindexed.contains("") || unindexed.contains(key)) {
                return true;
            }
            for (int i = key.indexOf('/'); i >= 0; i = key.indexOf('/', i + 1)) {
                if (unindexed.contains(key.substring(0, i))) {
                    return true;
                }
            }
            return false;
        }
    }
}
