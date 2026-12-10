package com.smd.gctcore.common.mixin.thermaldynamics;

import cofh.thermaldynamics.gui.container.ContainerDuctConnection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = ContainerDuctConnection.class, remap = false)
abstract class MixinFilterGrid {
    @Shadow(remap = false) @Final public int gridWidth;

    @ModifyConstant(method = "<init>", constant = @Constant(intValue = 89), require = 1)
    private int gctcore$leaveRoomForQuantityControls(int center) {
        return gridWidth > 5 ? center - 10 : center;
    }
}
