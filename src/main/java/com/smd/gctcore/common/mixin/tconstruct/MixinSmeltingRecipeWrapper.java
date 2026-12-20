package com.smd.gctcore.common.mixin.tconstruct;

import com.smd.gctcore.common.config.GCTMixinConfig;
import com.smd.gctcore.common.integration.jei.TConJeiFuelCache;
import com.smd.gctcore.common.integration.jei.TConJeiRecipeListPool;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.smeltery.MeltingRecipe;
import slimeknights.tconstruct.plugin.jei.smelting.SmeltingRecipeWrapper;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Avoids cloning all smeltery fuels per MeltingRecipe in JEI, skips redundant
 * {@link FluidStack#copy()} calls, and shares immutable input/output wrapper lists across
 * Smeltery, TComplement Melter, and TComplement High Oven wrappers.
 * HighOvenMeltingWrapper does not display liquid fuels in its category at all.
 */
@Mixin(value = SmeltingRecipeWrapper.class, remap = false)
public abstract class MixinSmeltingRecipeWrapper {

    private static final String HIGH_OVEN_WRAPPER_CLASS =
            "knightminer.tcomplement.plugin.jei.highoven.melting.HighOvenMeltingWrapper";

    @Shadow
    @Final
    @Mutable
    protected List<List<ItemStack>> inputs;

    @Shadow
    @Final
    @Mutable
    protected List<FluidStack> outputs;

    @Shadow
    @Final
    @Mutable
    protected List<FluidStack> fuels;

    @Shadow
    protected int temperature;

    @Redirect(
            method = "<init>(Lslimeknights/tconstruct/library/smeltery/MeltingRecipe;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lslimeknights/tconstruct/library/smeltery/MeltingRecipe;getResult()Lnet/minecraftforge/fluids/FluidStack;"
            ),
            remap = false
    )
    private FluidStack gctcore$reuseMeltingOutputFluid(MeltingRecipe recipe) {
        // Only skip per-wrapper FluidStack.copy() for exact MeltingRecipe during JeiStarter.load(),
        // where RETURN immediately replaces this.outputs with an isolated pooled FluidStack copy.
        if (!GCTMixinConfig.enableTinkerRecipeMemoryOptimization
                || recipe == null
                || recipe.getClass() != MeltingRecipe.class
                || recipe.output == null
                || recipe.output.getFluid() == null
                || recipe.output.tag != null
                || !TConJeiRecipeListPool.isLoading()) {
            return recipe.getResult();
        }
        return recipe.output;
    }

    @Redirect(
            method = "<init>(Lslimeknights/tconstruct/library/smeltery/MeltingRecipe;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lslimeknights/tconstruct/library/TinkerRegistry;getSmelteryFuels()Ljava/util/Collection;"
            ),
            remap = false
    )
    private Collection<FluidStack> gctcore$skipPerRecipeFuelClone() {
        return Collections.emptyList();
    }

    @Inject(
            method = "<init>(Lslimeknights/tconstruct/library/smeltery/MeltingRecipe;)V",
            at = @At("RETURN"),
            remap = false
    )
    private void gctcore$assignSharedFuels(MeltingRecipe recipe, CallbackInfo ci) {
        if (GCTMixinConfig.enableTinkerRecipeMemoryOptimization) {
            this.inputs = TConJeiRecipeListPool.sharedSmeltingInputs(recipe, this.inputs);
            if (this.outputs != null && this.outputs.size() == 1) {
                FluidStack out = this.outputs.get(0);
                List<FluidStack> interned = TConJeiRecipeListPool.internFluidList(out, this.outputs);
                if (interned == this.outputs && recipe != null && out != null && out == recipe.output) {
                    interned = Collections.singletonList(out.copy());
                }
                this.outputs = interned;
            }
        }
        if (HIGH_OVEN_WRAPPER_CLASS.equals(((Object) this).getClass().getName())) {
            this.fuels = Collections.emptyList();
            return;
        }
        this.fuels = TConJeiFuelCache.getSharedFuels(this.temperature);
    }
}
