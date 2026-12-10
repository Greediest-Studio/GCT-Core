package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import cofh.core.block.TilePowered;
import cofh.thermalexpansion.block.machine.TileMachineBase;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TileMachineBase.class, remap = false)
abstract class MixinMachineThroughput extends TilePowered {
    @Unique private static final int GCTCORE_MAX_RECIPES_PER_TICK = 64;

    @Shadow(remap = false) int processRem;
    @Shadow(remap = false) protected abstract boolean canStart();
    @Shadow(remap = false) protected abstract boolean canFinish();
    @Shadow(remap = false) protected abstract int calcEnergy();
    @Shadow(remap = false) protected abstract void processStart();
    @Shadow(remap = false) protected abstract void processFinish();
    @Shadow(remap = false) protected abstract void processOff();
    @Shadow(remap = false) protected abstract void transferInput();
    @Shadow(remap = false) protected abstract void transferOutput();
    @Shadow(remap = false) protected abstract void updateIfChanged(boolean previousActive);

    @Inject(method = {"update", "func_73660_a"}, at = @At("HEAD"), cancellable = true, require = 1)
    private void gctcore$useRemainingPower(CallbackInfo ci) {
        if (!ConductiveTier.isAdded(level)) return;
        ci.cancel();

        boolean previousActive = isActive;
        if (!isActive && redstoneControlOrDisable()) {
            if (timeCheck()) {
                transferOutput();
                transferInput();
            }
            if (timeCheckEighth() && canStart()) {
                processStart();
                isActive = true;
            }
        }
        if (isActive) {
            gctcore$processRecipes(Math.min(calcEnergy(), energyStorage.getEnergyStored()));
        }

        updateIfChanged(previousActive);
        chargeEnergy();
    }

    @Unique
    private void gctcore$processRecipes(int budget) {
        // Spend one tick's RF budget across recipes, checking inputs and output space each time.
        for (int completed = 0; completed < GCTCORE_MAX_RECIPES_PER_TICK; completed++) {
            if (processRem > 0 && budget > 0) {
                int spent = Math.min(processRem, Math.min(budget, energyStorage.getEnergyStored()));
                energyStorage.modifyEnergyStored(-spent);
                processRem -= spent;
                budget -= spent;
            }

            if (!canFinish()) {
                if (energyStorage.getEnergyStored() <= 0) processOff();
                return;
            }

            processFinish();
            if (!isActive) return;
            transferOutput();
            transferInput();
            if (!redstoneControlOrDisable() || !canStart()) {
                processOff();
                return;
            }
            processStart();
            if (budget <= 0 || processRem <= 0) return;
        }
    }
}
