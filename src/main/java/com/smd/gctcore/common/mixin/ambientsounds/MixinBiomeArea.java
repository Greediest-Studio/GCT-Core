package com.smd.gctcore.common.mixin.ambientsounds;

import com.smd.gctcore.client.AmbientBiomeCache;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.creativemd.ambientsounds.AmbientEnviroment$BiomeArea", remap = false)
public abstract class MixinBiomeArea {

    @Shadow @Final
    public Biome biome;

    @Inject(method = "checkBiome([Ljava/lang/String;)Z", at = @At("HEAD"),
            cancellable = true, remap = false, require = 1)
    private void gctcore$checkCachedBiome(String[] names, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(AmbientBiomeCache.matches(biome.getBiomeName(), names));
    }
}
