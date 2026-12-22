package com.smd.gctcore.common.mixin.mekanism;

import com.smd.gctcore.common.integration.mekanism.GctMekanismUpgrades;
import mekanism.common.Upgrade;
import mekanism.common.base.IUpgradeTile;
import mekanism.common.config.MekanismConfig;
import mekanism.common.util.MekanismUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MekanismUtils.class, remap = false)
public abstract class MixinMekanismUtils {

    @Inject(method = "getMaxEnergy(Lmekanism/common/base/IUpgradeTile;D)D",
            at = @At("RETURN"), cancellable = true)
    private static void gct$applyEnergyMk2Multiplier(IUpgradeTile mgmt, double def,
                                                     CallbackInfoReturnable<Double> cir) {
        if (GctMekanismUpgrades.ENERGY_MK2 == null || mgmt == null) {
            return;
        }
        int level = mgmt.getInstalledUpgrades(GctMekanismUpgrades.ENERGY_MK2);
        if (level > 0 && mgmt.getInstalledUpgrades(Upgrade.ENERGY) <= 0) {
            cir.setReturnValue(cir.getReturnValueD() * Math.pow(2, level));
        }
    }

    @Inject(method = "getEnergyPerTick(Lmekanism/common/base/IUpgradeTile;D)D",
            at = @At("RETURN"), cancellable = true)
    private static void gct$applyEnergyMk2Usage(IUpgradeTile mgmt, double def,
                                                CallbackInfoReturnable<Double> cir) {
        if (MekanismConfig.current().mekce.EnableUpgradeConfigure.val()) {
            return;
        }
        double multiplier = GctMekanismUpgrades.getEnergyMk2ConsumptionMultiplier(mgmt);
        if (multiplier != 1.0D) {
            cir.setReturnValue(cir.getReturnValueD() * multiplier);
        }
    }

    @Inject(method = "electricity(Lmekanism/common/base/IUpgradeTile;)D",
            at = @At("RETURN"), cancellable = true)
    private static void gct$applyEnergyMk2Electricity(IUpgradeTile tile,
                                                      CallbackInfoReturnable<Double> cir) {
        double multiplier = GctMekanismUpgrades.getEnergyMk2ConsumptionMultiplier(tile);
        if (multiplier != 1.0D) {
            cir.setReturnValue(cir.getReturnValueD() * multiplier);
        }
    }

    @Inject(method = "getBaseEnergyPerTick(Lmekanism/common/base/IUpgradeTile;D)D",
            at = @At("RETURN"), cancellable = true)
    private static void gct$applyEnergyMk2BaseUsage(IUpgradeTile mgmt, double def,
                                                    CallbackInfoReturnable<Double> cir) {
        double multiplier = GctMekanismUpgrades.getEnergyMk2ConsumptionMultiplier(mgmt);
        if (multiplier != 1.0D) {
            cir.setReturnValue(cir.getReturnValueD() * multiplier);
        }
    }
}
