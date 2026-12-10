package com.smd.gctcore.common.integration.thermalexpansion;

import cofh.thermalexpansion.block.dynamo.TileDynamoBase;
import cofh.thermalexpansion.block.machine.TileMachineBase;
import cofh.thermalexpansion.block.storage.TileCache;
import cofh.thermalexpansion.block.storage.TileCell;
import cofh.thermalexpansion.block.storage.TileStrongbox;
import cofh.thermalexpansion.block.storage.TileTank;
import net.minecraft.tileentity.TileEntity;

import java.util.Arrays;

public enum ConductiveTier {
    CONDUCTIVE(5, "Electronium", "Soularium", 16, 36),
    CRYSTALLINE(6, "Crystaltine", "Enderironex", 24, 49),
    THERMAL_ENTROPY(7, "Thermallite", "Heavyalloy", 36, 64);

    public static final int RESONANT = 4;
    public static final int FIRST_LEVEL = 5;
    public static final int MAX_LEVEL = 7;

    public final int level;
    public final String primary;
    public final String secondary;
    public final byte augmentSlots;
    public final int capacityFactor;

    ConductiveTier(int level, String primary, String secondary, int augmentSlots, int capacityFactor) {
        this.level = level;
        this.primary = primary;
        this.secondary = secondary;
        this.augmentSlots = (byte) augmentSlots;
        this.capacityFactor = capacityFactor;
    }

    public static boolean isAdded(int level) {
        return level >= FIRST_LEVEL && level <= MAX_LEVEL;
    }

    public static int incremental(int level) {
        return level - 1;
    }

    public static int conversion(int level) {
        return 32 + incremental(level);
    }

    public static int frame(int level, boolean filled) {
        return 128 + level + (filled ? 16 : 0);
    }

    public static int frameLevel(int metadata) {
        return metadata - (metadata >= 144 ? 144 : 128);
    }

    public static boolean isKit(int metadata) {
        return isAdded(metadata + 1) || isAdded(metadata - 31);
    }

    public static boolean supports(TileEntity tile) {
        return tile instanceof TileMachineBase || tile instanceof TileDynamoBase || tile instanceof TileTank
                || tile instanceof TileCell || tile instanceof TileCache || tile instanceof TileStrongbox;
    }

    public static int[] extend(int[] original) {
        return Arrays.copyOf(original, MAX_LEVEL + 1);
    }

    public static int[] extendCapacities(int[] original) {
        int[] extended = extend(original);
        for (ConductiveTier tier : values()) {
            extended[tier.level] = tier.scaleCapacity(original[RESONANT]);
        }
        return extended;
    }

    public int scaleCapacity(int resonant) {
        return (int) Math.min(Integer.MAX_VALUE, resonant * (long) capacityFactor / 25L);
    }
}
