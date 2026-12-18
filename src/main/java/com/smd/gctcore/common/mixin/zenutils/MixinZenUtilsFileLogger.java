package com.smd.gctcore.common.mixin.zenutils;

import com.smd.gctcore.common.optimization.ZenUtilsLogFlushRegistry;
import net.minecraftforge.fml.relauncher.Side;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import youyihj.zenutils.api.logger.LogLevel;
import youyihj.zenutils.impl.util.InternalUtils;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * {@code ZenUtilsFileLogger} opened {@code crafttweaker.log} with {@code new PrintWriter(bw, true)}
 * (autoFlush on every {@code println()}) and formatted every line with {@code PrintWriter.printf}
 * plus a regex replace even when no formatting code ({@code §}) is present, issuing ~68,000+
 * synchronous {@code write0} syscalls during startup. Using a 64 KiB buffered writer without
 * per-line autoFlush (flushing on errors, commands, script-load completion, and JVM shutdown)
 * eliminates the I/O bottleneck while keeping identical log output.
 */
@Pseudo
@Mixin(targets = "youyihj.zenutils.impl.runtime.ZenUtilsFileLogger", remap = false)
public abstract class MixinZenUtilsFileLogger {

    @Unique
    private static final int GCT_LOG_BUFFER_CHARS = 65536;

    @Shadow
    @Final
    private Path output;

    @Shadow
    private PrintWriter printWriter;

    @Shadow
    private String getTextWithoutFormattingCodes(String message) {
        return message;
    }

    @Shadow
    private Side getEffectiveSide() {
        return Side.CLIENT;
    }

    @Inject(method = "openWriter()V", at = @At("HEAD"), cancellable = true, require = 0)
    private void gctcore$openBufferedWriter(CallbackInfo ci) {
        try {
            BufferedWriter bw = new BufferedWriter(
                    new OutputStreamWriter(Files.newOutputStream(this.output), StandardCharsets.UTF_8),
                    GCT_LOG_BUFFER_CHARS
            );
            this.printWriter = new PrintWriter(bw, false);
            ZenUtilsLogFlushRegistry.register(this.printWriter);
            ci.cancel();
        } catch (IOException e) {
            throw new RuntimeException("Could not open log file " + this.output, e);
        }
    }

    @Inject(method = "getTextWithoutFormattingCodes(Ljava/lang/String;)Ljava/lang/String;", at = @At("HEAD"), cancellable = true, require = 0)
    private void gctcore$fastSkipStripFormatting(String message, CallbackInfoReturnable<String> cir) {
        if (message == null || message.indexOf('\u00a7') < 0) {
            cir.setReturnValue(message);
        }
    }

    @Inject(method = "log(Lyouyihj/zenutils/api/logger/LogLevel;Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void gctcore$fastWriteLogLine(LogLevel level, String message, CallbackInfo ci) {
        PrintWriter pw = this.printWriter;
        if (pw == null) {
            return;
        }
        String clean = this.getTextWithoutFormattingCodes(message);
        String state = InternalUtils.getLoaderState();
        Side side = this.getEffectiveSide();

        StringBuilder sb = new StringBuilder((clean != null ? clean.length() : 4) + 40);
        sb.append('[').append(state).append("][").append(side).append("][").append(level).append("] ").append(clean);
        pw.println(sb.toString());
        if (level == LogLevel.ERROR || level == LogLevel.FATAL) {
            pw.flush();
        }
        ci.cancel();
    }

    @Inject(method = "logCommand(Ljava/lang/String;)V", at = @At("RETURN"), require = 0)
    private void gctcore$flushOnCommand(String message, CallbackInfo ci) {
        PrintWriter pw = this.printWriter;
        if (pw != null) {
            pw.flush();
        }
    }

    @Inject(method = "logError(Ljava/lang/String;Ljava/lang/Throwable;)V", at = @At("RETURN"), require = 0)
    private void gctcore$flushOnThrowable(String message, Throwable exception, CallbackInfo ci) {
        PrintWriter pw = this.printWriter;
        if (pw != null) {
            pw.flush();
        }
    }
}
