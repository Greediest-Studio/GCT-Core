package com.smd.gctcore.common.mixin.tconstruct;

import com.smd.gctcore.common.config.GCTMixinConfig;
import com.smd.gctcore.common.integration.jei.TConJeiRecipeListPool;
import mezz.jei.api.gui.IDrawable;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.smeltery.CastingRecipe;
import slimeknights.tconstruct.plugin.jei.casting.CastingRecipeWrapper;

import java.util.List;

/**
 * Interns singleton {@code inputFluid} lists across {@link CastingRecipeWrapper} instances during
 * HEI/JEI loading.
 */
@Mixin(value = CastingRecipeWrapper.class, remap = false)
public abstract class MixinCastingRecipeWrapper {

    @Shadow
    @Final
    @Mutable
    protected List<FluidStack> inputFluid;

    @Inject(
            method = "<init>(Ljava/util/List;Lslimeknights/tconstruct/library/smeltery/CastingRecipe;Lmezz/jei/api/gui/IDrawable;)V",
            at = @At("RETURN"),
            remap = false
    )
    private void gctcore$internFluidListFromListCtor(
            List<ItemStack> casts, CastingRecipe recipe, IDrawable castingBlock, CallbackInfo ci) {
        gctcore$internInputFluid();
    }

    @Inject(
            method = "<init>(Lslimeknights/tconstruct/library/smeltery/CastingRecipe;Lmezz/jei/api/gui/IDrawable;)V",
            at = @At("RETURN"),
            remap = false
    )
    private void gctcore$internFluidListFromRecipeCtor(
            CastingRecipe recipe, IDrawable castingBlock, CallbackInfo ci) {
        gctcore$internInputFluid();
    }

    @Unique
    private void gctcore$internInputFluid() {
        if (!GCTMixinConfig.enableTinkerRecipeMemoryOptimization
                || this.inputFluid == null
                || this.inputFluid.size() != 1) {
            return;
        }
        FluidStack fluid = this.inputFluid.get(0);
        if (fluid != null) {
            this.inputFluid = TConJeiRecipeListPool.internFluidList(fluid, this.inputFluid);
        }
    }
}
