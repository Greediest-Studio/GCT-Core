package com.smd.gctcore.common.mixin.unidict;

import com.smd.gctcore.common.optimization.UniDictSuffixTrie;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Accelerates {@code UniOreDictionary.getThoseThatMatches(Pattern)} for UniDict's
 * literal suffix-alternation regex {@code (Metal1|Metal2|...)$} via {@link UniDictSuffixTrie}.
 */
@Pseudo
@Mixin(targets = "wanion.unidict.UniOreDictionary", remap = false)
public abstract class MixinUniOreDictionary {

    @Shadow
    @Final
    private static Map<String, Integer> nameToId;

    @Inject(
            method = "getThoseThatMatches(Ljava/util/regex/Pattern;)Ljava/util/List;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void gctcore$fastSuffixAlternation(Pattern pattern, CallbackInfoReturnable<List<Matcher>> cir) {
        List<Matcher> fast = UniDictSuffixTrie.matchSuffixAlternation(pattern, nameToId);
        if (fast != null) {
            cir.setReturnValue(fast);
        }
    }
}
