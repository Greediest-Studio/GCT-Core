package com.smd.gctcore.common.mixin.tconstruct;

import com.smd.gctcore.common.integration.smeltery.AlloyBlocking;
import net.minecraftforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.smeltery.AlloyRecipe;

import java.util.List;

@Mixin(value = AlloyRecipe.class, remap = false)
public abstract class MixinAlloyRecipe {
    @Shadow(remap = false)
    public abstract FluidStack getResult();

    @Inject(method = "matches", at = @At("HEAD"), cancellable = true)
    private void gctcore_matchUnblockedAlloy(List<FluidStack> inputs, CallbackInfoReturnable<Integer> cir) {
        if (AlloyBlocking.blocks(inputs, getResult())) {
            cir.setReturnValue(0);
        }
    }
}
