package com.smd.gctcore.common.integration.jei;

import com.smd.gctcore.common.config.GCTMixinConfig;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import slimeknights.tconstruct.library.smeltery.CastingRecipe;
import slimeknights.tconstruct.library.smeltery.ICastingRecipe;
import slimeknights.tconstruct.library.smeltery.MeltingRecipe;
import slimeknights.tconstruct.library.tools.IToolPart;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Bounded-lifetime, thread-safe deduplication pool active only during {@code JeiStarter.load(...)}.
 *
 * <p>HEI 4.39+ dispatches plugin registration and recipe wrapper creation across worker threads,
 * so this pool uses {@link ConcurrentHashMap}s rather than thread affinity. It shares immutable
 * input/output wrapper lists across Tinkers' Construct Smeltery, TComplement Melter, TComplement
 * High Oven, and Casting Table JEI wrappers, storing an isolated defensive {@link FluidStack#copy()}
 * per unique {@code (Fluid, amount)} so JEI display instances can never mutate live gameplay
 * recipes. Also optionally filters duplicate clay-cast tool-part pages from JEI while keeping
 * gameplay clay casts untouched.
 */
public final class TConJeiRecipeListPool {

    private static volatile boolean loading;
    private static volatile ConcurrentHashMap<IdentityKey<MeltingRecipe>, List<List<ItemStack>>> smeltingInputsByRecipe;
    private static volatile ConcurrentHashMap<FluidAmountKey, List<FluidStack>> fluidListPool;

    private TConJeiRecipeListPool() {}

    public static void beginLoad() {
        smeltingInputsByRecipe = new ConcurrentHashMap<>(4096);
        fluidListPool = new ConcurrentHashMap<>(1024);
        loading = true;
    }

    public static void endLoad() {
        loading = false;
        smeltingInputsByRecipe = null;
        fluidListPool = null;
    }

    public static boolean isLoading() {
        return loading;
    }

    public static List<List<ItemStack>> sharedSmeltingInputs(
            MeltingRecipe recipe, List<List<ItemStack>> candidate) {
        if (recipe == null || candidate == null || !loading) {
            return candidate;
        }
        ConcurrentHashMap<IdentityKey<MeltingRecipe>, List<List<ItemStack>>> map = smeltingInputsByRecipe;
        if (map == null) {
            return candidate;
        }
        IdentityKey<MeltingRecipe> key = new IdentityKey<>(recipe);
        List<List<ItemStack>> existing = map.get(key);
        if (existing != null) {
            return existing;
        }
        List<List<ItemStack>> raced = map.putIfAbsent(key, candidate);
        return raced != null ? raced : candidate;
    }

    public static List<FluidStack> internFluidList(FluidStack fluidStack, List<FluidStack> candidate) {
        if (fluidStack == null
                || fluidStack.getFluid() == null
                || fluidStack.tag != null
                || candidate == null
                || !loading) {
            return candidate;
        }
        ConcurrentHashMap<FluidAmountKey, List<FluidStack>> map = fluidListPool;
        if (map == null) {
            return candidate;
        }
        FluidAmountKey key = new FluidAmountKey(fluidStack.getFluid(), fluidStack.amount);
        List<FluidStack> existing = map.get(key);
        if (existing != null) {
            return existing;
        }
        // Store a single defensive FluidStack copy per unique (Fluid, amount) to isolate JEI display
        // objects from live MeltingRecipe.output / CastingRecipe.fluid instances.
        List<FluidStack> isolated = Collections.singletonList(fluidStack.copy());
        List<FluidStack> raced = map.putIfAbsent(key, isolated);
        return raced != null ? raced : isolated;
    }

    public static List<ICastingRecipe> filterTableCastingRecipesForJei(List<ICastingRecipe> recipes) {
        if (!GCTMixinConfig.hideTinkerClayCastToolPartsInJei || recipes == null || recipes.isEmpty()) {
            return recipes;
        }
        List<ICastingRecipe> filtered = new ArrayList<>(recipes.size());
        for (ICastingRecipe recipe : recipes) {
            if (!shouldHideClayCastToolPart(recipe)) {
                filtered.add(recipe);
            }
        }
        return filtered;
    }

    public static boolean shouldHideClayCastToolPart(ICastingRecipe irecipe) {
        if (!(irecipe instanceof CastingRecipe)) {
            return false;
        }
        CastingRecipe recipe = (CastingRecipe) irecipe;
        if (!recipe.consumesCast() || recipe.cast == null || TinkerSmeltery.clayCast == null) {
            return false;
        }
        ItemStack result = recipe.getResult();
        if (result == null || result.isEmpty() || !(result.getItem() instanceof IToolPart)) {
            return false;
        }
        List<ItemStack> castInputs = recipe.cast.getInputs();
        return castInputs != null
                && !castInputs.isEmpty()
                && castInputs.get(0).getItem() == TinkerSmeltery.clayCast;
    }

    private static final class IdentityKey<T> {
        final T ref;
        final int hash;

        IdentityKey(T ref) {
            this.ref = ref;
            this.hash = System.identityHashCode(ref);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof IdentityKey<?>)) return false;
            return this.ref == ((IdentityKey<?>) o).ref;
        }

        @Override
        public int hashCode() {
            return this.hash;
        }
    }

    private static final class FluidAmountKey {
        final Fluid fluid;
        final int amount;

        FluidAmountKey(Fluid fluid, int amount) {
            this.fluid = fluid;
            this.amount = amount;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof FluidAmountKey)) return false;
            FluidAmountKey other = (FluidAmountKey) o;
            return this.fluid == other.fluid && this.amount == other.amount;
        }

        @Override
        public int hashCode() {
            return 31 * System.identityHashCode(this.fluid) + this.amount;
        }
    }
}
