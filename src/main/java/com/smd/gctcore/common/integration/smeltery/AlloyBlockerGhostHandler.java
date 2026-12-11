package com.smd.gctcore.common.integration.smeltery;

import mezz.jei.api.gui.IGhostIngredientHandler;
import net.minecraftforge.fluids.FluidStack;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class AlloyBlockerGhostHandler implements IGhostIngredientHandler<GuiAlloyBlocker> {
    @Override
    public <I> List<Target<I>> getTargets(GuiAlloyBlocker gui, I ingredient, boolean doStart) {
        if(!(ingredient instanceof FluidStack)) {
            return Collections.emptyList();
        }

        List<Target<I>> targets = new ArrayList<>(TileAlloyBlocker.SLOT_COUNT);
        for(int slot = 0; slot < TileAlloyBlocker.SLOT_COUNT; slot++) {
            int index = slot;
            targets.add(new Target<I>() {
                @Override
                public Rectangle getArea() {
                    return gui.filterBounds(index);
                }

                @Override
                public void accept(I accepted) {
                    if(accepted instanceof FluidStack) {
                        gui.markFluid(index, ((FluidStack) accepted).getFluid());
                    }
                }
            });
        }
        return targets;
    }

    @Override
    public void onComplete() {}
}
