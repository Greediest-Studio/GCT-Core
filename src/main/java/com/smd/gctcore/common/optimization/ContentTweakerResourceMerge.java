package com.smd.gctcore.common.optimization;

import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.nio.file.FileVisitResult;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.FileVisitOption;
import java.util.EnumSet;

/** 保留合并开始前的文件，避免先覆盖、再从备份还原。 */
public final class ContentTweakerResourceMerge {
    private final Path target;
    private final Path backup;
    private final Set<Path> initialFiles = new HashSet<>();
    private long copiedFiles;
    private long skippedFiles;

    private ContentTweakerResourceMerge(Path target, Path backup) throws IOException {
        this.target = target;
        this.backup = backup;
        Files.walkFileTree(target, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (attrs.isRegularFile() || (attrs.isSymbolicLink() && Files.isRegularFile(file))) {
                    initialFiles.add(target.relativize(file));
                }
                return FileVisitResult.CONTINUE;
            }
        });
    }

    public static ContentTweakerResourceMerge create(File target, File backup) throws IOException {
        // 目标原先不存在时，NC 会在后续附加包才建立备份，其优先级规则不同。
        if (!target.isDirectory() || backup.exists()) return null;
        return new ContentTweakerResourceMerge(absolute(target), absolute(backup));
    }

    public void copyDirectory(File source, File destination) throws IOException {
        Path from = absolute(source);
        Path to = absolute(destination);
        if (from.equals(target) && to.equals(backup)) return;
        if (!to.equals(target)) {
            FileUtils.copyDirectory(source, destination);
            return;
        }
        // 仍使用 Commons IO 原复制逻辑，保留空目录和文件日期处理。
        // Reuse directory-enumeration attributes. Only files present before the first addon win.
        Files.walkFileTree(from, EnumSet.of(FileVisitOption.FOLLOW_LINKS), Integer.MAX_VALUE, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                if (!dir.equals(from)) Files.createDirectories(target.resolve(from.relativize(dir)));
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Path relative = from.relativize(file);
                if (initialFiles.contains(relative)) {
                    skippedFiles++;
                } else {
                    FileUtils.copyFile(file.toFile(), target.resolve(relative).toFile());
                    copiedFiles++;
                }
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private static Path absolute(File file) {
        return file.toPath().toAbsolutePath().normalize();
    }

    public int getInitialFileCount() { return initialFiles.size(); }
    public long getCopiedFiles() { return copiedFiles; }
    public long getSkippedFiles() { return skippedFiles; }
}
