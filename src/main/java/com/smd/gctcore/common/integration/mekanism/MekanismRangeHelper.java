package com.smd.gctcore.common.integration.mekanism;

import com.smd.gctcore.common.config.GCTCompatConfig;
import mekanism.common.Mekanism;
import mekanism.common.base.IUpgradeTile;
import mekanism.common.config.MekanismConfig;
import mekanism.common.content.miner.ThreadMinerSearch;
import mekanism.common.tile.machine.TileEntityDigitalMiner;

import javax.annotation.Nullable;

/**
 * Shared helpers for Digital Miner range upgrades.
 */
public final class MekanismRangeHelper {

    private static final int VANILLA_VISUAL_RADIUS_CAP = 64;

    private MekanismRangeHelper() {
    }

    public static int getMaxInstalled() {
        return Math.max(1, GCTCompatConfig.mekanismIntegration.digitalMinerRangeMaxInstalled);
    }

    public static int getBonusPerUpgrade() {
        return Math.max(0, GCTCompatConfig.mekanismIntegration.digitalMinerRangeBonusPerUpgrade);
    }

    public static double getEnergyMultiplierPerUpgrade() {
        return Math.max(1.0D, GCTCompatConfig.mekanismIntegration.digitalMinerRangeEnergyMultiplier);
    }

    public static int getInstalledRangeUpgrades(@Nullable IUpgradeTile tile) {
        if (tile == null || GctMekanismUpgrades.MINER_RANGE == null) {
            return 0;
        }
        return Math.max(0, tile.getInstalledUpgrades(GctMekanismUpgrades.MINER_RANGE));
    }

    public static int getBaseMaxRadius() {
        return Math.max(1, MekanismConfig.current().general.digitalMinerMaxRadius.val());
    }

    public static int getBonusRadius(@Nullable IUpgradeTile tile) {
        long bonus = (long) getInstalledRangeUpgrades(tile) * (long) getBonusPerUpgrade();
        return (int) Math.min(Integer.MAX_VALUE, Math.max(0L, bonus));
    }

    public static int getMaxRadius(@Nullable IUpgradeTile tile) {
        long total = (long) getBaseMaxRadius() + (long) getBonusRadius(tile);
        return (int) Math.min(Integer.MAX_VALUE, Math.max(1L, total));
    }

    public static int getMaxPossibleRadius() {
        long total = (long) getBaseMaxRadius() + (long) getMaxInstalled() * (long) getBonusPerUpgrade();
        return (int) Math.min(Integer.MAX_VALUE, Math.max(1L, total));
    }

    public static int getMaxVisualRadius(@Nullable IUpgradeTile tile) {
        return Math.max(VANILLA_VISUAL_RADIUS_CAP, getMaxRadius(tile));
    }

    public static int getMaxPossibleVisualRadius() {
        return Math.max(VANILLA_VISUAL_RADIUS_CAP, getMaxPossibleRadius());
    }

    public static double getEnergyMultiplier(@Nullable IUpgradeTile tile) {
        int installed = getInstalledRangeUpgrades(tile);
        if (installed <= 0) {
            return 1.0D;
        }
        double perUpgrade = getEnergyMultiplierPerUpgrade();
        if (perUpgrade <= 1.0D) {
            return 1.0D;
        }
        return Math.pow(perUpgrade, installed);
    }

    public static void clampRadiusIfNeeded(@Nullable TileEntityDigitalMiner miner) {
        if (miner == null) {
            return;
        }
        int maxRadius = getMaxRadius(miner);
        if (miner.getRadius() <= maxRadius) {
            return;
        }
        miner.setRadius(maxRadius);
        if (miner.hasWorld() && !miner.isRemote()) {
            boolean needsReset = miner.running
                    || (miner.searcher != null && miner.searcher.state != ThreadMinerSearch.State.IDLE)
                    || (miner.oresToMine != null && !miner.oresToMine.isEmpty());
            if (needsReset) {
                miner.reset();
            }
            Mekanism.packetHandler.sendUpdatePacket(miner);
            miner.markNoUpdateSync();
        }
    }
}
