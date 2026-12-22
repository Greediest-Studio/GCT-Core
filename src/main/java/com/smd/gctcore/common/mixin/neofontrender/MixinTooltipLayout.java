package com.smd.gctcore.common.mixin.neofontrender;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.smd.gctcore.client.InventoryTooltipScroll;
import net.minecraftforge.client.event.RenderTooltipEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Pseudo
@Mixin(targets = "neofontrender.addons.tooltips.TooltipLayout", remap = false)
abstract class MixinTooltipLayout {
    private static final String CALCULATE = "calculate(Lnet/minecraftforge/client/event/RenderTooltipEvent$Pre;[Z"
            + "Lneofontrender/addons/tooltips/TooltipConfig$Profile;"
            + "Lneofontrender/addons/tooltips/ThaumcraftTooltipCompat$Context;)Lneofontrender/addons/tooltips/TooltipLayout;";
    private static final String SCREEN_HEIGHT = "Lnet/minecraftforge/client/event/RenderTooltipEvent$Pre;getScreenHeight()I";

    // NFR 0.9.0 用 max(topY, min(cursorY, bottomY)) 定位，两个边界均已包含装饰、阴影和内边距。
    @WrapOperation(method = {CALCULATE, "calculateThaumcraft"},
            slice = @Slice(from = @At(value = "INVOKE", target = SCREEN_HEIGHT)),
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(II)I", ordinal = 0), require = 2)
    private static int gctcore$captureBottom(int cursorY, int bottomY, Operation<Integer> original,
                                              @Share("bottomY") LocalIntRef bottom) {
        bottom.set(bottomY);
        return original.call(cursorY, bottomY);
    }

    @WrapOperation(method = {CALCULATE, "calculateThaumcraft"},
            slice = @Slice(from = @At(value = "INVOKE", target = SCREEN_HEIGHT)),
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(II)I", ordinal = 0), require = 2)
    private static int gctcore$scrollTooltip(int topY, int clampedY, Operation<Integer> original,
                                              @Local(argsOnly = true) RenderTooltipEvent.Pre event,
                                              @Share("bottomY") LocalIntRef bottom) {
        return InventoryTooltipScroll.position(event.getStack(), event.getX(), event.getY(),
                original.call(topY, clampedY), topY, bottom.get());
    }
}
