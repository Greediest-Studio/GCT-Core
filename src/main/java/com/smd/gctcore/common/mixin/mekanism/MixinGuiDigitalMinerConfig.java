package com.smd.gctcore.common.mixin.mekanism;

import com.smd.gctcore.common.integration.mekanism.MekanismRangeHelper;
import mekanism.client.gui.machine.GuiDigitalMinerConfig;
import mekanism.common.MekanismLang;
import mekanism.common.config.MekanismConfig;
import mekanism.common.config.options.IntOption;
import mekanism.common.tile.machine.TileEntityDigitalMiner;
import net.minecraft.util.text.ITextComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Updates Digital Miner Config GUI radius input limit, clamping, and display
 * to respect installed Range Upgrades.
 */
@Mixin(value = GuiDigitalMinerConfig.class, remap = false)
public abstract class MixinGuiDigitalMinerConfig {

    @Redirect(
            method = "addGuiElements",
            at = @At(value = "INVOKE", target = "Lmekanism/common/config/options/IntOption;val()I")
    )
    private int gct$getRadiusFieldMaxLengthSource(IntOption option) {
        if (option == MekanismConfig.current().general.digitalMinerMaxRadius) {
            TileEntityDigitalMiner tile = ((GuiDigitalMinerConfig) (Object) this).getTileEntity();
            return Math.max(MekanismRangeHelper.getMaxRadius(tile), MekanismRangeHelper.getMaxPossibleRadius());
        }
        return option.val();
    }

    @Redirect(
            method = "setRadius",
            at = @At(value = "INVOKE", target = "Lmekanism/common/config/options/IntOption;val()I")
    )
    private int gct$getClientMaxRadius(IntOption option) {
        if (option == MekanismConfig.current().general.digitalMinerMaxRadius) {
            TileEntityDigitalMiner tile = ((GuiDigitalMinerConfig) (Object) this).getTileEntity();
            return MekanismRangeHelper.getMaxRadius(tile);
        }
        return option.val();
    }

    @Redirect(
            method = "drawForegroundText",
            at = @At(value = "INVOKE", target = "Lmekanism/common/MekanismLang;translate([Ljava/lang/Object;)Lnet/minecraft/util/text/ITextComponent;")
    )
    private ITextComponent gct$formatRadiusWithMax(MekanismLang lang, Object[] args) {
        if (lang == MekanismLang.MINER_RADIUS) {
            TileEntityDigitalMiner tile = ((GuiDigitalMinerConfig) (Object) this).getTileEntity();
            if (MekanismRangeHelper.getInstalledRangeUpgrades(tile) > 0) {
                return lang.translate(tile.getRadius() + "/" + MekanismRangeHelper.getMaxRadius(tile));
            }
        }
        return lang.translate(args);
    }
}
