package com.smd.gctcore.common.mixin.vanilla;

import net.minecraftforge.client.ClientCommandHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Copies the list returned by {@code getTabCompletions} in {@link ClientCommandHandler#autoComplete(String)}
 * into a fresh mutable {@link ArrayList} before Forge rewrites its elements in-place with {@link List#set(int, Object)}.
 *
 * <p>Cleanroom's {@code SuggestionUpdater} invokes {@code ClientCommandHandler.instance.autoComplete}
 * on every chat keystroke. Client commands whose {@code getTabCompletions} returns an unmodifiable list
 * (e.g. Flare's {@code /flarec}) otherwise crash with {@link UnsupportedOperationException}, and commands
 * returning a shared/cached list would have their internal list mutated in-place.</p>
 */
@Mixin(value = ClientCommandHandler.class, remap = false)
public abstract class MixinClientCommandHandler {

    @ModifyVariable(
            method = "autoComplete(Ljava/lang/String;)V",
            at = @At(value = "STORE", ordinal = 0),
            ordinal = 0,
            remap = false
    )
    private List<String> gctcore$copyAutoCompleteList(List<String> commands) {
        if (commands == null || commands.isEmpty()) {
            return Collections.emptyList();
        }
        return new ArrayList<>(commands);
    }
}
