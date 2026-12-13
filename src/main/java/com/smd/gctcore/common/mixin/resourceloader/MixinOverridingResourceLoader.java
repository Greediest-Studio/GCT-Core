package com.smd.gctcore.common.mixin.resourceloader;

import com.smd.gctcore.client.DirectoryResourcePackIndex;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.File;

@Pseudo
@Mixin(targets = "lumien.resourceloader.loader.OverridingResourceLoader", remap = false)
public abstract class MixinOverridingResourceLoader {

    @Shadow
    boolean debug;

    @Unique
    private File gctcore$overridingRoot;

    @Inject(method = {
            "func_110589_b(Lnet/minecraft/util/ResourceLocation;)Z",
            "resourceExists(Lnet/minecraft/util/ResourceLocation;)Z"
    }, at = @At("HEAD"), cancellable = true, require = 0)
    private void gctcore$indexedResourceExists(ResourceLocation location, CallbackInfoReturnable<Boolean> cir) {
        if (this.debug || location == null) {
            return;
        }
        File root = gctcore$overridingRoot;
        if (root == null) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc == null || mc.gameDir == null) {
                return;
            }
            root = new File(mc.gameDir, "oresources");
            gctcore$overridingRoot = root;
        }
        cir.setReturnValue(DirectoryResourcePackIndex.existsFile(root, location.getNamespace(), location.getPath()));
    }
}
