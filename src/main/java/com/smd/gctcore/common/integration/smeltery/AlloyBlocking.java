package com.smd.gctcore.common.integration.smeltery;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import slimeknights.tconstruct.library.smeltery.SmelteryTank;

import java.util.List;
import java.util.Set;

public final class AlloyBlocking {
    private static final ThreadLocal<AlloyBlocking> ACTIVE = new ThreadLocal<>();

    private final SmelteryTank tank;
    private final Set<String> blockedOutputs;

    private AlloyBlocking(SmelteryTank tank, Set<String> blockedOutputs) {
        this.tank = tank;
        this.blockedOutputs = blockedOutputs;
    }

    public static void run(SmelteryTank tank, Set<String> blockedOutputs, Runnable alloying) {
        AlloyBlocking previous = ACTIVE.get();
        ACTIVE.set(new AlloyBlocking(tank, blockedOutputs));
        try {
            alloying.run();
        } finally {
            if (previous == null) {
                ACTIVE.remove();
            } else {
                ACTIVE.set(previous);
            }
        }
    }

    public static boolean blocks(List<FluidStack> inputs, FluidStack result) {
        AlloyBlocking active = ACTIVE.get();
        if (active == null || inputs != active.tank.getFluids() || result == null) return false;
        Fluid fluid = result.getFluid();
        return fluid != null && active.blockedOutputs.contains(fluid.getName());
    }
}
