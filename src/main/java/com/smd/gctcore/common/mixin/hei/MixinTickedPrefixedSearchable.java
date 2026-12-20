package com.smd.gctcore.common.mixin.hei;

import com.smd.gctcore.common.integration.jei.HeiTooltipState;
import mezz.jei.Internal;
import mezz.jei.api.search.ISearchIndexBuilder;
import mezz.jei.config.Config;
import mezz.jei.gui.ingredients.IIngredientListElement;
import mezz.jei.ingredients.IngredientFilter;
import mezz.jei.search.IndexBuildQueue;
import mezz.jei.search.PrefixInfo;
import mezz.jei.search.PrefixedSearchable;
import mezz.jei.search.TickedPrefixedSearchable;
import net.minecraft.client.Minecraft;
import net.minecraft.util.NonNullList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.RejectedExecutionException;

@Mixin(value = TickedPrefixedSearchable.class, remap = false)
public abstract class MixinTickedPrefixedSearchable extends PrefixedSearchable {

    @Shadow(remap = false)
    @Final
    private Queue<IIngredientListElement<?>> pending;

    @Shadow(remap = false)
    private boolean ticking;

    @Unique
    private volatile boolean gctcore$baking = false;

    @Unique
    private volatile boolean gctcore$cancelled = false;

    @Unique
    private Queue<IIngredientListElement<?>> gctcore$postBakePending = null;

    protected MixinTickedPrefixedSearchable(
            ISearchIndexBuilder<IIngredientListElement<?>> searchIndexBuilder,
            PrefixInfo prefixInfo
    ) {
        super(searchIndexBuilder, prefixInfo);
    }

    @Unique
    private boolean gctcore$isTooltip() {
        return this.prefixInfo != null && this.prefixInfo.getPrefix() == '#';
    }

    @Inject(method = "finish()V", at = @At("HEAD"), cancellable = true, remap = false)
    private void gctcore$skipTooltipSyncFinish(CallbackInfo ci) {
        if (gctcore$isTooltip() && !this.gctcore$cancelled && this.searchIndex == null
                && (this.ticking || this.gctcore$baking || !this.pending.isEmpty())) {
            ci.cancel();
        }
    }

    @Redirect(
            method = "onClientTick(Lnet/minecraftforge/fml/common/gameevent/TickEvent$ClientTickEvent;)V",
            at = @At(value = "INVOKE", target = "Lmezz/jei/search/IndexBuildQueue;submitOrRun(Ljava/lang/Runnable;)V"),
            remap = false
    )
    private void gctcore$bakeAsyncIfQueueClosed(IndexBuildQueue queue, Runnable task) {
        if (!gctcore$isTooltip()) {
            queue.submitOrRun(task);
            return;
        }
        this.gctcore$baking = true;
        Runnable wrapped = () -> {
            try {
                task.run();
            } finally {
                Minecraft.getMinecraft().addScheduledTask(this::gctcore$finishBakeOnClientThread);
            }
        };
        if (queue.isRunning()) {
            try {
                queue.submit(wrapped);
                return;
            } catch (RejectedExecutionException ignored) {
            }
        }
        Thread thread = new Thread(wrapped, "HEI Tooltip Index Baker");
        thread.setDaemon(true);
        thread.start();
    }

    @Inject(method = "submit(Lmezz/jei/gui/ingredients/IIngredientListElement;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void gctcore$deferSubmitWhileBaking(IIngredientListElement<?> ingredient, CallbackInfo ci) {
        if (this.gctcore$baking) {
            gctcore$enqueuePostBake(ingredient);
            ci.cancel();
        }
    }

    @Inject(method = "submitAll(Lnet/minecraft/util/NonNullList;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void gctcore$trackOrDeferSubmitAll(NonNullList<IIngredientListElement> ingredients, CallbackInfo ci) {
        if (this.gctcore$baking) {
            for (IIngredientListElement<?> element : ingredients) {
                gctcore$enqueuePostBake(element);
            }
            ci.cancel();
            return;
        }
        if (gctcore$isTooltip() && this.searchIndex == null && this.prefixInfo.getMode() != Config.SearchMode.DISABLED) {
            this.gctcore$cancelled = false;
            HeiTooltipState.activeBuilder = this;
        }
    }

    @Inject(method = "cancel()V", at = @At("HEAD"), remap = false)
    private void gctcore$onCancel(CallbackInfo ci) {
        this.gctcore$cancelled = true;
        this.gctcore$baking = false;
        if (HeiTooltipState.activeBuilder == this) {
            HeiTooltipState.activeBuilder = null;
        }
        if (this.gctcore$postBakePending != null) {
            this.gctcore$postBakePending.clear();
        }
    }

    @Unique
    private void gctcore$finishBakeOnClientThread() {
        this.gctcore$baking = false;
        if (HeiTooltipState.activeBuilder == this) {
            HeiTooltipState.activeBuilder = null;
        }
        if (this.gctcore$cancelled) {
            if (this.gctcore$postBakePending != null) {
                this.gctcore$postBakePending.clear();
                this.gctcore$postBakePending = null;
            }
            return;
        }
        if (this.gctcore$postBakePending != null) {
            if (this.searchIndex != null) {
                IIngredientListElement<?> element;
                while ((element = this.gctcore$postBakePending.poll()) != null) {
                    super.submit(element);
                }
            } else {
                this.gctcore$postBakePending.clear();
            }
            this.gctcore$postBakePending = null;
        }
        if (Internal.hasIngredientFilter()) {
            IngredientFilter filter = Internal.getIngredientFilter();
            filter.invalidateCache();
            String filterText = Config.getFilterText();
            Config.SearchMode mode = this.prefixInfo.getMode();
            if (filterText != null && !filterText.isEmpty()
                    && (mode == Config.SearchMode.ENABLED
                    || (mode == Config.SearchMode.REQUIRE_PREFIX && filterText.indexOf('#') >= 0))) {
                filter.notifyListenersOfChange();
            }
        }
    }

    @Unique
    private void gctcore$enqueuePostBake(IIngredientListElement<?> element) {
        if (this.gctcore$postBakePending == null) {
            this.gctcore$postBakePending = new ArrayDeque<>();
        }
        this.gctcore$postBakePending.add(element);
    }
}
