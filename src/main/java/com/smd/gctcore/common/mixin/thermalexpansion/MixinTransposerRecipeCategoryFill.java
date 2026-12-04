package com.smd.gctcore.common.mixin.thermalexpansion;

import cofh.thermalexpansion.plugins.jei.machine.transposer.TransposerRecipeWrapper;
import com.llamalad7.mixinextras.sugar.Local;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.ingredients.IIngredientRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Pseudo
@Mixin(targets = "cofh.thermalexpansion.plugins.jei.machine.transposer.TransposerRecipeCategoryFill", remap = false)
public abstract class MixinTransposerRecipeCategoryFill {

    @Inject(method = "getRecipes", at = @At(value = "NEW",
            target = "cofh/thermalexpansion/plugins/jei/machine/transposer/TransposerRecipeWrapperMulti", ordinal = 0),
            cancellable = true, require = 1)
    private static void gctcore$keepMaterialRecipes(IGuiHelper guiHelper, IIngredientRegistry ingredientRegistry,
            CallbackInfoReturnable<List<TransposerRecipeWrapper>> ci, @Local(ordinal = 0) List<TransposerRecipeWrapper> recipes) {
        // 普通材料配方已生成；跳过药水、喷溅药水、滞留药水、药水箭、流体球的分组展示及后续通用容器扫描。
        ci.setReturnValue(recipes);
    }
}
