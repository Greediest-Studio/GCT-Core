package com.smd.gctcore.common.mixin.enderio;

import com.enderio.core.common.util.NNList;
import com.enderio.core.common.util.stackable.Things;
import com.smd.gctcore.common.optimization.SagMillBallIndex;
import com.smd.gctcore.common.optimization.SagMillBallIndex.IndexedBall;
import crazypants.enderio.base.recipe.IRecipeInput;
import crazypants.enderio.base.recipe.ThingsRecipeInput;
import crazypants.enderio.base.recipe.sagmill.GrindingBall;
import crazypants.enderio.base.recipe.sagmill.IGrindingMultiplier;
import crazypants.enderio.base.recipe.sagmill.SagMillRecipeManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.LoaderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;

/**
 * Indexes {@link SagMillRecipeManager#balls} by {@link Item} once mod loading reaches
 * {@link LoaderState#AVAILABLE} (after {@code Things.init} resolves OreDictionary entries).
 * Eliminates per-tooltip linear scanning of all grinding balls and StellarCore's {@code WeakHashMap}
 * churn inside {@code Things.contains(ItemStack)} across tens of thousands of non-ball items.
 */
@Mixin(value = SagMillRecipeManager.class, remap = false)
public abstract class MixinSagMillRecipeManager {

    @Shadow
    @Final
    private NNList<GrindingBall> balls;

    @Unique
    private volatile SagMillBallIndex gctcore$ballIndex;

    @Inject(method = "addBall(Lcrazypants/enderio/base/recipe/sagmill/GrindingBall;)V", at = @At("RETURN"))
    private void gctcore$invalidateBallsOnAdd(GrindingBall ball, CallbackInfo ci) {
        this.gctcore$ballIndex = null;
    }

    @Inject(method = "getGrindballFromStack(Lnet/minecraft/item/ItemStack;)Lcrazypants/enderio/base/recipe/sagmill/IGrindingMultiplier;",
            at = @At("HEAD"), cancellable = true)
    private void gctcore$fastGetGrindballFromStack(ItemStack stack, CallbackInfoReturnable<IGrindingMultiplier> cir) {
        if (stack == null || stack.isEmpty()) {
            cir.setReturnValue(null);
            return;
        }
        if (!Loader.instance().hasReachedState(LoaderState.AVAILABLE)) {
            return;
        }
        SagMillBallIndex idx = this.gctcore$ballIndex;
        if (idx == null || !idx.matches(this.balls)) {
            idx = gctcore$buildIndex(this.balls);
            this.gctcore$ballIndex = idx;
        }
        List<IndexedBall> candidates = idx.byItem.get(stack.getItem());
        List<IndexedBall> fallback = idx.fallback;
        if (candidates == null && fallback.isEmpty()) {
            cir.setReturnValue(null);
            return;
        }
        if (fallback.isEmpty()) {
            for (int i = 0, len = candidates.size(); i < len; i++) {
                GrindingBall ball = candidates.get(i).ball;
                if (ball.isInput(stack)) {
                    cir.setReturnValue(ball);
                    return;
                }
            }
            cir.setReturnValue(null);
            return;
        }
        if (candidates == null) {
            for (int i = 0, len = fallback.size(); i < len; i++) {
                GrindingBall ball = fallback.get(i).ball;
                if (ball.isInput(stack)) {
                    cir.setReturnValue(ball);
                    return;
                }
            }
            cir.setReturnValue(null);
            return;
        }
        // Merge candidates and fallback in exact original list order
        int ci = 0, fi = 0;
        int cLen = candidates.size(), fLen = fallback.size();
        while (ci < cLen || fi < fLen) {
            IndexedBall next;
            if (fi >= fLen || (ci < cLen && candidates.get(ci).order < fallback.get(fi).order)) {
                next = candidates.get(ci++);
            } else {
                next = fallback.get(fi++);
            }
            if (next.ball.isInput(stack)) {
                cir.setReturnValue(next.ball);
                return;
            }
        }
        cir.setReturnValue(null);
    }

    @Unique
    private static SagMillBallIndex gctcore$buildIndex(NNList<GrindingBall> list) {
        int size = list.size();
        IdentityHashMap<Item, List<IndexedBall>> byItem = new IdentityHashMap<>(Math.max(16, size * 2));
        List<IndexedBall> fallback = null;
        for (int i = 0; i < size; i++) {
            GrindingBall ball = list.get(i);
            if (ball == null) {
                continue;
            }
            IndexedBall entry = new IndexedBall(i, ball);
            IRecipeInput ri = ((AccessorGrindingBall) (Object) ball).gctcore$getRecipeInput();
            boolean indexed = false;
            if (ri instanceof ThingsRecipeInput) {
                Things things = ((AccessorThingsRecipeInput) ri).gctcore$getThings();
                if (things != null) {
                    NNList<Item> items = things.getItems();
                    if (items != null && !items.isEmpty()) {
                        for (int j = 0, jLen = items.size(); j < jLen; j++) {
                            Item item = items.get(j);
                            if (item == null) {
                                continue;
                            }
                            List<IndexedBall> bucket = byItem.get(item);
                            if (bucket == null) {
                                bucket = new ArrayList<>(2);
                                byItem.put(item, bucket);
                            }
                            if (bucket.isEmpty() || bucket.get(bucket.size() - 1) != entry) {
                                bucket.add(entry);
                            }
                        }
                        indexed = true;
                    } else if (things.getItemStacksRaw().isEmpty()) {
                        // Empty Things matches no ItemStack
                        indexed = true;
                    }
                }
            }
            if (!indexed) {
                if (fallback == null) {
                    fallback = new ArrayList<>(4);
                }
                fallback.add(entry);
            }
        }
        GrindingBall first = size > 0 ? list.get(0) : null;
        GrindingBall last = size > 0 ? list.get(size - 1) : null;
        return new SagMillBallIndex(byItem, fallback != null ? fallback : Collections.emptyList(), size, first, last);
    }
}
