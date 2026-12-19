package com.smd.gctcore.common.mixin.lycanitesmobs;

import com.smd.gctcore.client.LycanitesLazyObjHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Prevents {@code ModelCreatureObj.initModel}'s diagnostic {@code wavefrontParts.isEmpty()} check
 * from triggering eager OBJ parsing during startup.
 */
@Pseudo
@Mixin(targets = "com.lycanitesmobs.client.model.ModelCreatureObj", remap = false)
public abstract class MixinModelCreatureObj {

    @Inject(
            method = "initModel(Ljava/lang/String;Lcom/lycanitesmobs/core/info/ModInfo;Ljava/lang/String;)Lcom/lycanitesmobs/client/model/ModelCreatureObj;",
            at = @At("HEAD"),
            require = 0
    )
    private void gctcore$enterInitModel(CallbackInfoReturnable<?> cir) {
        LycanitesLazyObjHelper.enterInitModel();
    }

    @Inject(
            method = "initModel(Ljava/lang/String;Lcom/lycanitesmobs/core/info/ModInfo;Ljava/lang/String;)Lcom/lycanitesmobs/client/model/ModelCreatureObj;",
            at = @At("RETURN"),
            require = 0
    )
    private void gctcore$exitInitModel(CallbackInfoReturnable<?> cir) {
        LycanitesLazyObjHelper.exitInitModel();
    }
}
