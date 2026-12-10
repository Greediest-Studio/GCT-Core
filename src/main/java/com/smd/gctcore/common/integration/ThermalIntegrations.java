package com.smd.gctcore.common.integration;

import com.smd.gctcore.common.integration.thermalcultivation.ThermalCultivationIntegration;
import com.smd.gctcore.common.integration.thermaldynamics.ThermalDynamicsIntegration;
import com.smd.gctcore.common.integration.thermalexpansion.ThermalExpansionIntegration;
import com.smd.gctcore.common.integration.thermalinnovation.ThermalInnovationIntegration;
import net.minecraftforge.fml.common.Loader;

public final class ThermalIntegrations {
    private ThermalIntegrations() {}

    public static boolean enabled(String mod) {
        return Loader.isModLoaded(mod) && Loader.isModLoaded("thermalfoundation")
                && Loader.isModLoaded("cofhcore");
    }

    public static void preInit() {
        if (enabled("thermalexpansion")) ThermalExpansionIntegration.init();
        if (enabled("thermaldynamics")) ThermalDynamicsIntegration.init();
        if (enabled("thermalcultivation")) ThermalCultivationIntegration.init();
        if (enabled("thermalinnovation")) ThermalInnovationIntegration.init();
    }
}
