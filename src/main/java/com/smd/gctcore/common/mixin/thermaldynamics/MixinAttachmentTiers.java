package com.smd.gctcore.common.mixin.thermaldynamics;

import cofh.thermaldynamics.item.ItemFilter;
import cofh.thermaldynamics.item.ItemRetriever;
import cofh.thermaldynamics.item.ItemServo;
import com.smd.gctcore.common.integration.thermaldynamics.ThermalDynamicsIntegration;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = {ItemServo.class, ItemFilter.class, ItemRetriever.class}, remap = false)
abstract class MixinAttachmentTiers {
    @ModifyConstant(method = {"getSubItems", "func_150895_a", "getRarity", "func_77613_e",
            "getAttachment", "addInformation", "func_77624_a"},
            constant = @Constant(intValue = 5), require = 4)
    private int gctcore$tierCount(int original) {
        ThermalDynamicsIntegration.ensureTierTablesConfigured();
        return ConductiveTier.MAX_LEVEL + 1;
    }
}
