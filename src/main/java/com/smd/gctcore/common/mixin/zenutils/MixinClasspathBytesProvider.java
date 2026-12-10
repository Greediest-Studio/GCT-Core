package com.smd.gctcore.common.mixin.zenutils;

import com.smd.gctcore.common.util.AdvancementResourceScope;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.Path;

@Pseudo
@Mixin(targets = "youyihj.zenutils.impl.member.bytecode.ClasspathBytesProvider$1", remap = false)
public abstract class MixinClasspathBytesProvider {

    @Redirect(
            method = "visitFile(Ljava/nio/file/Path;Ljava/nio/file/attribute/BasicFileAttributes;)Ljava/nio/file/FileVisitResult;",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/nio/file/FileSystems;newFileSystem(Ljava/nio/file/Path;Ljava/lang/ClassLoader;)Ljava/nio/file/FileSystem;",
                    remap = false
            )
    )
    private FileSystem gctcore$openModJarReadOnly(Path path, ClassLoader loader) throws IOException {
        return AdvancementResourceScope.openReadOnly(path, loader);
    }
}
