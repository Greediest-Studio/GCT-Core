package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import cofh.thermalexpansion.render.RenderStrongbox;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = RenderStrongbox.class, remap = false)
abstract class MixinStrongboxRenderer {
    @ModifyConstant(method = {"render(Lcofh/thermalexpansion/block/storage/TileStrongbox;DDDFIF)V", "renderItem"},
            constant = @Constant(intValue = 5), require = 2)
    private int gctcore$creativeStrongboxIndex(int index) {
        return ConductiveTier.MAX_LEVEL + 1;
    }
}
