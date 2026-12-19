package com.smd.gctcore.common.mixin.lycanitesmobs;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

/**
 * Accessor for {@code objObjects} declared on {@code com.lycanitesmobs.client.obj.ObjModel}
 * (superclass of {@code TessellatorModel}).
 */
@Pseudo
@Mixin(targets = "com.lycanitesmobs.client.obj.ObjModel", remap = false)
public interface AccessorObjModel {

    @Accessor(value = "objObjects", remap = false)
    @SuppressWarnings("rawtypes")
    void gctcore$setObjObjects(List objObjects);
}
