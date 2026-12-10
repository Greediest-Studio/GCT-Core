package com.smd.gctcore.common.mixin.thermaldynamics;

import cofh.thermaldynamics.duct.attachments.filter.FilterLogic;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

@Mixin(value = FilterLogic.class, remap = false)
abstract class MixinFilterStats {
    @Shadow(remap = false) @Final @Mutable public static int[] maxFilterItems;
    @Shadow(remap = false) @Final @Mutable public static int[] maxFilterItemWidth;
    @Shadow(remap = false) @Final @Mutable public static int[][] minLevels;
    @Shadow(remap = false) @Final @Mutable public static int[][] maxLevels;
    @Shadow(remap = false) public static int[] options;

    @Inject(method = "<clinit>", at = @At("RETURN"), require = 1)
    private static void gctcore$extendFiltering(CallbackInfo ci) {
        int resonant = ConductiveTier.RESONANT;
        maxFilterItems = ConductiveTier.extend(maxFilterItems);
        maxFilterItemWidth = ConductiveTier.extend(maxFilterItemWidth);
        options = ConductiveTier.extend(options);
        minLevels = Arrays.copyOf(minLevels, ConductiveTier.MAX_LEVEL + 1);
        maxLevels = Arrays.copyOf(maxLevels, ConductiveTier.MAX_LEVEL + 1);
        for (ConductiveTier tier : ConductiveTier.values()) {
            int level = tier.level;
            maxFilterItems[level] = 18;
            maxFilterItemWidth[level] = 6;
            options[level] = options[resonant];
            minLevels[level] = minLevels[resonant].clone();
            maxLevels[level] = maxLevels[resonant].clone();
            maxLevels[level][FilterLogic.levelRetainSize] = 320 + 192 * (level - resonant);
        }
    }
}
