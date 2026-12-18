package com.smd.gctcore.common.mixin.zenutils;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import youyihj.zenutils.api.logger.ILogFilter;
import youyihj.zenutils.api.logger.LogLevel;
import youyihj.zenutils.api.logger.ScriptPosition;

import java.util.Set;

/**
 * {@code LogOption.isBlock()} unconditionally called {@code ScriptPosition.current()} ->
 * {@code Thread.currentThread().getStackTrace()} on every single CraftTweaker log line (~68k+ lines
 * during startup) even when {@code filters} is empty or only contains {@code RegexLogFilter}s.
 * Short-circuiting empty filters and computing {@link ScriptPosition} lazily removes thousands of
 * stack walks while keeping identical filtering behavior.
 */
@Pseudo
@Mixin(targets = "youyihj.zenutils.api.logger.LogOption", remap = false)
public abstract class MixinLogOption {

    @Unique
    private static final String GCT_REGEX_FILTER_CLASS = "youyihj.zenutils.api.logger.RegexLogFilter";

    @Shadow
    private LogLevel minLogLevel;

    @Shadow
    @Final
    private Set<ILogFilter> filters;

    @Shadow
    private void fromCrTConfig() {
    }

    @Inject(method = "isBlock", at = @At("HEAD"), cancellable = true, require = 0)
    private void gctcore$lazyScriptPositionIsBlock(LogLevel level, String message, CallbackInfoReturnable<Boolean> cir) {
        this.fromCrTConfig();
        if (level.compareTo(this.minLogLevel) < 0) {
            cir.setReturnValue(Boolean.TRUE);
            return;
        }
        if (this.filters.isEmpty()) {
            cir.setReturnValue(Boolean.FALSE);
            return;
        }

        ScriptPosition position = null;
        boolean positionResolved = false;
        for (ILogFilter filter : this.filters) {
            if (GCT_REGEX_FILTER_CLASS.equals(filter.getClass().getName())) {
                if (filter.isBlock(message, level, null)) {
                    cir.setReturnValue(Boolean.TRUE);
                    return;
                }
            } else {
                if (!positionResolved) {
                    position = ScriptPosition.current();
                    positionResolved = true;
                }
                if (filter.isBlock(message, level, position)) {
                    cir.setReturnValue(Boolean.TRUE);
                    return;
                }
            }
        }
        cir.setReturnValue(Boolean.FALSE);
    }
}
