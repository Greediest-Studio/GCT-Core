package com.smd.gctcore.common.mixin.abyssalCraft;

import com.shinoow.abyssalcraft.api.necronomicon.NecroData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * {@link NecroData.Page}'s private {@code verify(Object)} calls
 * {@code TextureUtil.readBufferedImage(stream)} on every page's {@code ResourceLocation} icon and
 * immediately discards the decoded {@link BufferedImage} (~590ms of PNG inflation during init).
 * <p>
 * Validating that the resource stream opens and yields at least one byte (and properly closing the
 * stream) preserves missing-texture fallback while skipping full PNG decoding.
 */
@Mixin(value = NecroData.Page.class, remap = false)
public abstract class MixinNecroDataPage {

    @Redirect(
            method = "verify(Ljava/lang/Object;)Ljava/lang/Object;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/texture/TextureUtil;readBufferedImage(Ljava/io/InputStream;)Ljava/awt/image/BufferedImage;",
                    remap = true
            ),
            require = 0
    )
    private BufferedImage gctcore$verifyStreamWithoutFullPngDecode(InputStream stream) throws IOException {
        if (stream == null) {
            throw new IOException("Null NecroData icon stream");
        }
        try (InputStream in = stream) {
            if (in.read() == -1) {
                throw new IOException("Empty NecroData icon resource");
            }
        }
        return null;
    }
}
