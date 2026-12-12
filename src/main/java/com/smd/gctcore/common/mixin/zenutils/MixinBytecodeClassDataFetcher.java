package com.smd.gctcore.common.mixin.zenutils;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "youyihj.zenutils.impl.member.bytecode.BytecodeClassDataFetcher", remap = false)
public abstract class MixinBytecodeClassDataFetcher {
    @Shadow private boolean closed;

    // findClass already converts JVM names to binary names, but only after both cache lookups.
    @ModifyVariable(method = "forName(Ljava/lang/String;)Lyouyihj/zenutils/impl/member/ClassData;",
            at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private String gctcore$normalizeClassKey(String name) {
        return closed || name.indexOf('/') < 0 ? name : name.replace('/', '.');
    }
}
