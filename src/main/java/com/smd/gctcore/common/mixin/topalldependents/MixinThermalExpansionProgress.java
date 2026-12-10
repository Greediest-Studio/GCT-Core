package com.smd.gctcore.common.mixin.topalldependents;

import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

@Pseudo
@Mixin(targets = "com.wdcftgg.topalldependents.mods.topaddons.addons.AddonThermalExpansion", remap = false)
abstract class MixinThermalExpansionProgress {
    @Shadow(remap = false) @Final @Mutable private static int[][] PROGRESS_COLOURS;

    @Inject(method = "<clinit>", at = @At("RETURN"), require = 1)
    private static void gctcore$addTierProgressColours(CallbackInfo ci) {
        if (PROGRESS_COLOURS.length > ConductiveTier.MAX_LEVEL) return;

        PROGRESS_COLOURS = Arrays.copyOf(PROGRESS_COLOURS, ConductiveTier.MAX_LEVEL + 1);
        PROGRESS_COLOURS[ConductiveTier.CONDUCTIVE.level] = new int[] {0xff3a439b, 0xff2b3274};
        PROGRESS_COLOURS[ConductiveTier.CRYSTALLINE.level] = new int[] {0xff8fcde9, 0xff6b9ab0};
        PROGRESS_COLOURS[ConductiveTier.THERMAL_ENTROPY.level] = new int[] {0xffdaffff, 0xffa4bfbf};
    }
}
