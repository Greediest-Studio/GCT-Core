package com.smd.gctcore.common.mixin.base;

import com.smd.gctcore.client.DirectoryResourcePackIndex;
import net.minecraft.client.resources.AbstractResourcePack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.File;

@Pseudo
@Mixin(targets = "com.teamacronymcoders.base.util.files.DirectoryResourcePack", remap = false)
public abstract class MixinDirectoryResourcePack extends AbstractResourcePack {

    protected MixinDirectoryResourcePack(File resourcePackFileIn) {
        super(resourcePackFileIn);
    }

    @Inject(method = {
            "func_110593_b(Ljava/lang/String;)Z",
            "hasResourceName(Ljava/lang/String;)Z"
    }, at = @At("HEAD"), cancellable = true, require = 0)
    private void gctcore$indexedHasResourceName(String name, CallbackInfoReturnable<Boolean> cir) {
        if (name == null) {
            cir.setReturnValue(false);
            return;
        }
        String relative = name.replace("assets/", "");
        cir.setReturnValue(DirectoryResourcePackIndex.existsAny(this.resourcePackFile, relative));
    }
}
