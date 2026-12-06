package com.smd.gctcore.common.items.mekanism;

import com.smd.gctcore.common.integration.mekanism.GctMekanismUpgrades;
import com.smd.gctcore.common.integration.mekanism.MekanismRangeHelper;
import mekanism.common.Upgrade;
import mekanism.common.base.IUpgradeItem;
import mekanism.common.base.IUpgradeTile;
import mekanism.common.tile.machine.TileEntityDigitalMiner;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

/**
 * Mekanism upgrade that expands the Digital Miner's maximum horizontal mining radius.
 */
public class ItemMinerRangeUpgrade extends Item implements IUpgradeItem {

    public ItemMinerRangeUpgrade() {
        setRegistryName("miner_range_upgrade");
        setTranslationKey("gctcore.miner_range_upgrade");
        setCreativeTab(CreativeTabs.MISC);
        setMaxStackSize(GctMekanismUpgrades.MAX_MINER_RANGE_STACK_SIZE);
    }

    @Override
    public Upgrade getUpgradeType(ItemStack stack) {
        return GctMekanismUpgrades.MINER_RANGE;
    }

    @Override
    public boolean canInstallUpgrade(ItemStack stack, IUpgradeTile tile) {
        return tile instanceof TileEntityDigitalMiner;
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.UNCOMMON;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        int bonus = MekanismRangeHelper.getBonusPerUpgrade();
        int maxInstalled = MekanismRangeHelper.getMaxInstalled();
        double energyMult = MekanismRangeHelper.getEnergyMultiplierPerUpgrade();

        tooltip.add(TextFormatting.GRAY + I18n.format("tooltip.gctcore.miner_range_upgrade.desc"));
        tooltip.add(TextFormatting.GREEN + I18n.format("tooltip.gctcore.miner_range_upgrade.bonus", bonus, maxInstalled));
        if (energyMult > 1.0001D) {
            DecimalFormat fmt = new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));
            tooltip.add(TextFormatting.YELLOW + I18n.format("tooltip.gctcore.miner_range_upgrade.energy", fmt.format(energyMult)));
        }
        tooltip.add(TextFormatting.DARK_GRAY + I18n.format("tooltip.gctcore.miner_range_upgrade.install"));
    }
}
