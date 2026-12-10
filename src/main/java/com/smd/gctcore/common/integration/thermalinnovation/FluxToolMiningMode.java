package com.smd.gctcore.common.integration.thermalinnovation;

import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;

public enum FluxToolMiningMode {
    AREA_5_DEPTH_3(5, 3),
    AREA_7(7, 1),
    AREA_5_DEPTH_5(5, 5),
    AREA_9(9, 1),
    AREA_7_DEPTH_3(7, 3);

    public static final int FIRST_MODE = 5;
    private static final FluxToolMiningMode[] MODES = values();

    public final int radius;
    public final int depth;

    FluxToolMiningMode(int width, int depth) {
        this.radius = width / 2;
        this.depth = depth;
    }

    public static int modeCount(ConductiveTier tier) {
        switch (tier) {
            case CONDUCTIVE: return FIRST_MODE + 1;
            case CRYSTALLINE: return FIRST_MODE + 3;
            case THERMAL_ENTROPY: return FIRST_MODE + MODES.length;
            default: throw new AssertionError(tier);
        }
    }

    public static FluxToolMiningMode find(int mode, int availableModes) {
        return mode >= FIRST_MODE && mode < availableModes && mode - FIRST_MODE < MODES.length
                ? MODES[mode - FIRST_MODE] : null;
    }
}
