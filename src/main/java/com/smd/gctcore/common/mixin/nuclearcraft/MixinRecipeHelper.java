package com.smd.gctcore.common.mixin.nuclearcraft;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import nc.recipe.AbstractRecipeHandler;
import nc.recipe.BasicRecipe;
import nc.recipe.BasicRecipeHandler;
import nc.recipe.IngredientSorption;
import nc.recipe.RecipeHelper;
import nc.recipe.ingredient.ChanceFluidIngredient;
import nc.recipe.ingredient.EmptyFluidIngredient;
import nc.recipe.ingredient.FluidArrayIngredient;
import nc.recipe.ingredient.FluidIngredient;
import nc.recipe.ingredient.IFluidIngredient;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Inverts {@link RecipeHelper#validFluids(BasicRecipeHandler, Set)} from
 * {@code O(AllRegisteredFluids * Recipes)} to {@code O(Recipes + AllRegisteredFluids)}
 * by collecting accepted {@link Fluid}s directly from each recipe's fluid ingredients.
 * Falls back cleanly for custom handler overrides or non-standard {@link IFluidIngredient} types.
 */
@Pseudo
@Mixin(targets = "nc.recipe.RecipeHelper", remap = false)
public abstract class MixinRecipeHelper {

    @Unique
    private static final ConcurrentHashMap<Class<?>, Boolean> GCTCORE$STANDARD_VALID_FLUID_CHECK =
            new ConcurrentHashMap<>();

    @Inject(
            method = "validFluids(Lnc/recipe/BasicRecipeHandler;Ljava/util/Set;)Ljava/util/List;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void gctcore$fastValidFluids(
            BasicRecipeHandler recipes,
            Set<String> exceptions,
            CallbackInfoReturnable<List<Set<String>>> cir
    ) {
        if (recipes == null || !gctcore$usesStandardIsValidFluidInput(recipes.getClass())) {
            return;
        }
        List<BasicRecipe> recipeList = recipes.getRecipeList();
        Set<Fluid> acceptedFluids = Collections.newSetFromMap(new IdentityHashMap<>());
        List<IFluidIngredient> unknownIngredients = null;

        if (recipeList != null) {
            for (int i = 0, n = recipeList.size(); i < n; i++) {
                BasicRecipe recipe = recipeList.get(i);
                if (recipe == null) {
                    continue;
                }
                List<IFluidIngredient> fluidIngredients = recipe.getFluidIngredients();
                if (fluidIngredients == null) {
                    continue;
                }
                for (int j = 0, m = fluidIngredients.size(); j < m; j++) {
                    unknownIngredients = gctcore$collectIngredient(
                            fluidIngredients.get(j), acceptedFluids, unknownIngredients);
                }
            }
        }

        Set<String> validFluids = new ObjectOpenHashSet<>();
        Map<String, Fluid> registered = FluidRegistry.getRegisteredFluids();
        boolean hasUnknown = unknownIngredients != null && !unknownIngredients.isEmpty();

        for (Map.Entry<String, Fluid> entry : registered.entrySet()) {
            String name = entry.getKey();
            if (exceptions != null && exceptions.contains(name)) {
                continue;
            }
            Fluid fluid = entry.getValue();
            if (acceptedFluids.contains(fluid)) {
                validFluids.add(name);
            } else if (hasUnknown) {
                FluidStack fs = new FluidStack(fluid, 1000);
                for (int k = 0, u = unknownIngredients.size(); k < u; k++) {
                    if (unknownIngredients.get(k).match(fs, IngredientSorption.NEUTRAL).matches()) {
                        validFluids.add(name);
                        break;
                    }
                }
            }
        }

        int fluidIn = recipes.getFluidInputSize();
        int fluidOut = recipes.getFluidOutputSize();
        List<Set<String>> validFluidList = new ArrayList<>(fluidIn + fluidOut);
        for (int i = 0; i < fluidIn; i++) {
            validFluidList.add(validFluids);
        }
        for (int i = 0; i < fluidOut; i++) {
            validFluidList.add(null);
        }
        cir.setReturnValue(validFluidList);
    }

    @Unique
    private static List<IFluidIngredient> gctcore$collectIngredient(
            IFluidIngredient ing,
            Set<Fluid> acceptedFluids,
            List<IFluidIngredient> unknownIngredients
    ) {
        if (ing == null || ing instanceof EmptyFluidIngredient) {
            return unknownIngredients;
        }
        if (ing.getClass() == FluidIngredient.class) {
            FluidStack stack = ((FluidIngredient) ing).stack;
            if (stack != null && stack.tag == null) {
                Fluid fluid = stack.getFluid();
                if (fluid != null) {
                    acceptedFluids.add(fluid);
                }
            }
            return unknownIngredients;
        }
        if (ing.getClass() == FluidArrayIngredient.class) {
            List<IFluidIngredient> list = ((FluidArrayIngredient) ing).ingredientList;
            if (list != null) {
                for (int i = 0, n = list.size(); i < n; i++) {
                    unknownIngredients = gctcore$collectIngredient(list.get(i), acceptedFluids, unknownIngredients);
                }
            }
            return unknownIngredients;
        }
        if (ing.getClass() == ChanceFluidIngredient.class) {
            return gctcore$collectIngredient(((ChanceFluidIngredient) ing).ingredient, acceptedFluids, unknownIngredients);
        }
        if (unknownIngredients == null) {
            unknownIngredients = new ArrayList<>(4);
        }
        unknownIngredients.add(ing);
        return unknownIngredients;
    }

    @Unique
    private static boolean gctcore$usesStandardIsValidFluidInput(Class<?> handlerClass) {
        Boolean cached = GCTCORE$STANDARD_VALID_FLUID_CHECK.get(handlerClass);
        if (cached != null) {
            return cached;
        }
        boolean standard;
        try {
            standard = handlerClass.getMethod("isValidFluidInput", FluidStack.class)
                    .getDeclaringClass() == AbstractRecipeHandler.class;
        } catch (Throwable ignored) {
            standard = false;
        }
        GCTCORE$STANDARD_VALID_FLUID_CHECK.put(handlerClass, standard);
        return standard;
    }
}
