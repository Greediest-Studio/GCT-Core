package com.smd.gctcore.common.integration.mekanism;

import com.smd.gctcore.Tags;
import com.smd.gctcore.misc.ItemRegistry;
import mekanism.api.EnumColor;
import mekanism.common.Upgrade;
import mekanism.common.base.IUpgradeTile;
import mekanism.common.config.MekanismConfig;
import mekanism.common.tile.machine.TileEntityDigitalMiner;
import mekanism.common.tile.prefab.TileEntityContainerBlock;
import mekanism.common.util.LangUtils;
import mekanism.common.util.MekanismUtils;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Loader;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Custom Mekanism upgrades registered by Gct-Core.
 * <p>
 * Item: {@code gctcore:mining_level_upgrade}<br>
 * NBT key (default): {@code gctMiningLevel} — integer harvest level.<br>
 * Item: {@code gctcore:energy_mk2_upgrade}<br>
 * Item: {@code gctcore:miner_range_upgrade}
 */
public final class GctMekanismUpgrades {

    public static final int MAX_ENERGY_MK2_LEVEL = 8;
    public static final int MAX_ENERGY_MK2_STACK_SIZE = 64;
    public static final int MAX_MINER_RANGE_STACK_SIZE = 64;
    public static Upgrade MINING_LEVEL;
    public static Upgrade ENERGY_MK2;
    public static Upgrade MINER_RANGE;

    private GctMekanismUpgrades() {
    }

    public static void init() {
        if (!Loader.isModLoaded("mekanism") || MINING_LEVEL != null) {
            return;
        }
        MINING_LEVEL = Upgrade.builder(Tags.MOD_ID, "mining_level")
                .maxInstalled(1)
                .maxItemStackSize(1)
                .color(EnumColor.ORANGE)
                .stack(GctMekanismUpgrades::createStack)
                .info(GctMekanismUpgrades::miningLevelInfo)
                .register();
        ENERGY_MK2 = Upgrade.builder(Tags.MOD_ID, "energy_mk2")
                .maxInstalled(MAX_ENERGY_MK2_LEVEL)
                .maxItemStackSize(MAX_ENERGY_MK2_STACK_SIZE)
                .color(EnumColor.AQUA)
                .stack(GctMekanismUpgrades::createEnergyMk2Stack)
                .info(GctMekanismUpgrades::energyMk2Info)
                .onChanged(GctMekanismUpgrades::onEnergyMk2Changed)
                .conflictsWith(Upgrade.ENERGY)
                .register();
        MINER_RANGE = Upgrade.builder(Tags.MOD_ID, "miner_range")
                .maxInstalled(MekanismRangeHelper::getMaxInstalled)
                .maxItemStackSize(MAX_MINER_RANGE_STACK_SIZE)
                .color(EnumColor.BRIGHT_GREEN)
                .stack(GctMekanismUpgrades::createMinerRangeStack)
                .info(GctMekanismUpgrades::minerRangeInfo)
                .onChanged(GctMekanismUpgrades::onMinerRangeChanged)
                .register();
    }

    private static ItemStack createStack(int count) {
        if (ItemRegistry.MINING_LEVEL_UPGRADE == null) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = new ItemStack(ItemRegistry.MINING_LEVEL_UPGRADE, Math.max(1, count));
        MekanismHarvestHelper.writeMiningLevelToStack(stack, 0);
        return stack;
    }

    /**
     * Shown in the upgrade window when this upgrade is selected.
     */
    private static List<String> miningLevelInfo(Upgrade upgrade, IUpgradeTile tile) {
        List<String> info = new ArrayList<>(1);
        int level = 0;
        if (tile instanceof DigitalMinerHarvestAccess) {
            level = ((DigitalMinerHarvestAccess) tile).gct$getMiningLevel();
        }
        info.add(LangUtils.localize("upgrade.mining_level.info") + ": " + level);
        return info;
    }

    public static boolean isMiningLevelUpgrade(Upgrade upgrade) {
        return MINING_LEVEL != null && upgrade == MINING_LEVEL;
    }

    private static ItemStack createEnergyMk2Stack(int count) {
        if (ItemRegistry.ENERGY_MK2_UPGRADE == null) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(ItemRegistry.ENERGY_MK2_UPGRADE, Math.max(1, count));
    }

    public static double getEnergyMk2ConsumptionMultiplier(IUpgradeTile tile) {
        if (ENERGY_MK2 == null || tile == null) {
            return 1.0D;
        }
        int level = tile.getInstalledUpgrades(ENERGY_MK2);
        if (level <= 0 || tile.getInstalledUpgrades(Upgrade.ENERGY) > 0) {
            return 1.0D;
        }
        float fraction = MekanismUtils.fractionUpgrades(tile, ENERGY_MK2);
        if (fraction <= 0.0F) {
            return 1.0D;
        }
        int maxMultiplier = MekanismConfig.current().general.maxUpgradeMultiplier.val();
        if (maxMultiplier <= 0) {
            return 1.0D;
        }
        return Math.pow(maxMultiplier, -fraction);
    }

    public static List<String> energyMk2Info(Upgrade upgrade, IUpgradeTile tile) {
        List<String> info = new ArrayList<>(1);
        int installed = tile == null ? 0 : tile.getInstalledUpgrades(upgrade);
        double multiplier = Math.pow(2, installed);
        info.add(LangUtils.localize("gui.upgrades.effect") + ": " + MekanismUtils.exponential(multiplier) + "x");
        return info;
    }

    private static void onEnergyMk2Changed(Upgrade upgrade, TileEntityContainerBlock tile, int previousAmount, int amount) {
        if (tile != null) {
            tile.recalculateUpgradables(Upgrade.ENERGY);
        }
    }

    public static boolean isEnergyMk2Upgrade(Upgrade upgrade) {
        return ENERGY_MK2 != null && upgrade == ENERGY_MK2;
    }

    private static ItemStack createMinerRangeStack(int count) {
        if (ItemRegistry.MINER_RANGE_UPGRADE == null) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(ItemRegistry.MINER_RANGE_UPGRADE, Math.max(1, count));
    }

    public static List<String> minerRangeInfo(Upgrade upgrade, IUpgradeTile tile) {
        List<String> info = new ArrayList<>(3);
        int bonus = MekanismRangeHelper.getBonusRadius(tile);
        int maxRadius = MekanismRangeHelper.getMaxRadius(tile);
        info.add(LangUtils.localize("upgrade.miner_range.bonus") + ": +" + bonus);
        info.add(LangUtils.localize("upgrade.miner_range.max_radius") + ": " + maxRadius);
        double energyMultiplier = MekanismRangeHelper.getEnergyMultiplier(tile);
        if (energyMultiplier > 1.0001D) {
            DecimalFormat fmt = new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));
            info.add(LangUtils.localize("upgrade.miner_range.energy") + ": " + fmt.format(energyMultiplier) + "x");
        }
        return info;
    }

    private static void onMinerRangeChanged(Upgrade upgrade, TileEntityContainerBlock tile, int previousAmount, int amount) {
        if (tile instanceof TileEntityDigitalMiner) {
            MekanismRangeHelper.clampRadiusIfNeeded((TileEntityDigitalMiner) tile);
        }
    }

    public static boolean isMinerRangeUpgrade(Upgrade upgrade) {
        return MINER_RANGE != null && upgrade == MINER_RANGE;
    }
}
