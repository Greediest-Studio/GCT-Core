package com.smd.gctcore.common.mixin.hammercore;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * HammerLib's {@code DaylengthSplashes} static initializer synchronously fetches
 * {@code mods.zeith.org} on the client main thread when {@code GuiMainMenu} first opens.
 * Returning {@code null} skips the network request and leaves {@code DAYLENGTH_SPLASHES} empty.
 */
@Pseudo
@Mixin(targets = "com.zeitheron.hammercore.client.witty.DaylengthSplashes", remap = false)
public abstract class MixinDaylengthSplashes {

    @Redirect(
            method = "<clinit>",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/zeitheron/hammercore/lib/zlib/io/IOUtils;downloadjsonOrLoadFromInternal(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/Object;",
                    remap = false
            )
    )
    private static Object gctcore$skipDaylengthSplashDownload(String url, String internalPath) {
        return null;
    }
}
