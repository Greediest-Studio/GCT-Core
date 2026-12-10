package com.smd.gctcore.common.mixin.hammercore;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Short-circuits {@code ModSourceAdapter.load()} so HammerLib does not make background HTTPS
 * requests to {@code api.stopmodreposts.org} / {@code assets.zeith.org} or spawn its timeout thread.
 */
@Pseudo
@Mixin(targets = "com.zeitheron.hammercore.utils.java.io.win32.ModSourceAdapter", remap = false)
public abstract class MixinModSourceAdapter {

    @Inject(method = "load", at = @At("HEAD"), cancellable = true)
    private static void gctcore$skipIllegalSitesLoad(CallbackInfoReturnable<CompletableFuture<List<?>>> cir) {
        cir.setReturnValue(CompletableFuture.completedFuture(Collections.emptyList()));
    }
}
