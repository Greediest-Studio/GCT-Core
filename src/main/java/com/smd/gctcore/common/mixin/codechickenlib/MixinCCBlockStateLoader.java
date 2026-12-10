package com.smd.gctcore.common.mixin.codechickenlib;

import com.smd.gctcore.common.util.AdvancementResourceScope;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.Path;

@Pseudo
@Mixin(targets = "codechicken.lib.model.loader.blockstate.CCBlockStateLoader", remap = false)
public abstract class MixinCCBlockStateLoader {

    @Redirect(
            method = "loadFactories(Lnet/minecraftforge/fml/common/ModContainer;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/nio/file/FileSystems;newFileSystem(Ljava/nio/file/Path;Ljava/lang/ClassLoader;)Ljava/nio/file/FileSystem;",
                    remap = false
            )
    )
    private static FileSystem gctcore$openModJarReadOnly(Path path, ClassLoader loader) throws IOException {
        return AdvancementResourceScope.openReadOnly(path, loader);
    }
}
