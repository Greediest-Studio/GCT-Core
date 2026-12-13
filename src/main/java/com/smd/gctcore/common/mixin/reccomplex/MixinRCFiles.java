package com.smd.gctcore.common.mixin.reccomplex;

import com.smd.gctcore.common.util.AdvancementResourceScope;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.io.IOException;
import java.net.URI;
import java.nio.file.FileSystem;
import java.util.Map;

@Pseudo
@Mixin(targets = "ivorius.reccomplex.files.RCFiles", remap = false)
public abstract class MixinRCFiles {

    @Redirect(
            method = "resourceToPath(Ljava/net/URL;)Ljava/nio/file/Path;",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/nio/file/FileSystems;getFileSystem(Ljava/net/URI;)Ljava/nio/file/FileSystem;",
                    remap = false
            )
    )
    private static FileSystem gctcore$getPooledArchive(URI uri) {
        return AdvancementResourceScope.getFileSystemOrPooled(uri);
    }

    @Redirect(
            method = "resourceToPath(Ljava/net/URL;)Ljava/nio/file/Path;",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/nio/file/FileSystems;newFileSystem(Ljava/net/URI;Ljava/util/Map;)Ljava/nio/file/FileSystem;",
                    remap = false
            )
    )
    private static FileSystem gctcore$openArchiveReadOnly(URI uri, Map<String, ?> env) throws IOException {
        return AdvancementResourceScope.openReadOnly(uri, env);
    }

    @Redirect(
            method = "closeQuietly(Ljava/nio/file/FileSystem;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/nio/file/FileSystem;close()V",
                    remap = false
            )
    )
    private static void gctcore$skipClosingPooledArchive(FileSystem fs) throws IOException {
        AdvancementResourceScope.closeFileSystem(fs);
    }
}
