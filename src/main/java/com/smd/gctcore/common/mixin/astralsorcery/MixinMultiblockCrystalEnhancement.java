package com.smd.gctcore.common.mixin.astralsorcery;

import com.smd.gctcore.common.integration.astralsorcery.EternalCollectorCrystalBlock;
import hellfirepvp.astralsorcery.common.lib.BlocksAS;
import hellfirepvp.astralsorcery.common.registry.multiblock.MultiblockCrystalEnhancement;
import hellfirepvp.astralsorcery.common.structure.array.PatternBlockArray;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MultiblockCrystalEnhancement.class, remap = false)
public abstract class MixinMultiblockCrystalEnhancement extends PatternBlockArray {

    protected MixinMultiblockCrystalEnhancement(ResourceLocation registryName) {
        super(registryName);
    }

    @Inject(method = "load", at = @At("RETURN"), require = 1)
    private void gctcore$allowEternalCollectorCrystal(CallbackInfo callbackInfo) {
        addBlock(BlockPos.ORIGIN, BlocksAS.celestialCollectorCrystal.getDefaultState(),
                state -> state.getBlock() == BlocksAS.celestialCollectorCrystal
                        || state.getBlock() instanceof EternalCollectorCrystalBlock);
    }
}
