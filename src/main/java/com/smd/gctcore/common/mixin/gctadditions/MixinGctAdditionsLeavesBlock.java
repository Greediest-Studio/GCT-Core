package com.smd.gctcore.common.mixin.gctadditions;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Pseudo
@Mixin(targets = "com.shiver.gct_additions.common.blocks.GctAdditionsLeavesBlock", remap = false)
abstract class MixinGctAdditionsLeavesBlock {
    // 1.1.2 passes zero to Random.nextInt in BlockLeaves.getDrops. Fixed builds have no zero to replace.
    @ModifyConstant(method = {"getSaplingDropChance", "func_176232_d"},
            constant = @Constant(intValue = 0), require = 0, expect = 0)
    private int gctcore$fixSaplingDropChance(int original) {
        return 20;
    }
}
