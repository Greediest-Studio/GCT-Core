package com.smd.gctcore.common.mixin.lycanitesmobs;

import com.smd.gctcore.client.LycanitesLazyObjHelper;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;

/**
 * Defers reading and parsing Lycanites Mobs Wavefront OBJ files from {@code TessellatorModel.<init>}
 * until the model's {@code objObjects} list is actually accessed during rendering.
 */
@Pseudo
@Mixin(targets = "com.lycanitesmobs.client.obj.TessellatorModel", remap = false)
public abstract class MixinTessellatorModel {

    @Unique
    private ResourceLocation gctcore$deferredLocation;

    @Redirect(
            method = "<init>(Lnet/minecraft/util/ResourceLocation;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/resources/IResourceManager;getResource(Lnet/minecraft/util/ResourceLocation;)Lnet/minecraft/client/resources/IResource;",
                    remap = true
            ),
            require = 0
    )
    private IResource gctcore$deferResourceRead(IResourceManager manager, ResourceLocation location) {
        this.gctcore$deferredLocation = location;
        return LycanitesLazyObjHelper.EMPTY_RESOURCE;
    }

    @Redirect(
            method = "<init>(Lnet/minecraft/util/ResourceLocation;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/lycanitesmobs/client/obj/OBJLoader;loadModel(Ljava/lang/String;Ljava/lang/String;)Ljava/util/HashMap;",
                    remap = false
            ),
            require = 0
    )
    @SuppressWarnings("rawtypes")
    private HashMap gctcore$deferObjParse(@Coerce Object objLoader, String basePath, String objText) {
        return new HashMap();
    }

    @Inject(method = "<init>(Lnet/minecraft/util/ResourceLocation;)V", at = @At("RETURN"), require = 0)
    private void gctcore$installLazyObjList(ResourceLocation location, CallbackInfo ci) {
        ResourceLocation targetLoc = this.gctcore$deferredLocation != null ? this.gctcore$deferredLocation : location;
        if (targetLoc != null) {
            ((AccessorObjModel) this).gctcore$setObjObjects(
                    LycanitesLazyObjHelper.createLazyObjList(this.getClass().getClassLoader(), targetLoc));
        }
    }
}
