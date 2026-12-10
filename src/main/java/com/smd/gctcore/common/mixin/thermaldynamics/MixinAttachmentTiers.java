package com.smd.gctcore.common.mixin.thermaldynamics;

import cofh.thermaldynamics.item.ItemFilter;
import cofh.thermaldynamics.item.ItemRetriever;
import cofh.thermaldynamics.item.ItemServo;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import net.minecraft.item.EnumRarity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

@Mixin(value = {ItemServo.class, ItemFilter.class, ItemRetriever.class}, remap = false)
abstract class MixinAttachmentTiers {
    @Shadow(remap = false) public static EnumRarity[] rarity;

    @Inject(method = "<clinit>", at = @At("RETURN"), require = 1)
    private static void gctcore$extendRarity(CallbackInfo ci) {
        rarity = Arrays.copyOf(rarity, ConductiveTier.MAX_LEVEL + 1);
        Arrays.fill(rarity, ConductiveTier.FIRST_LEVEL, rarity.length, EnumRarity.RARE);
    }

    @ModifyConstant(method = {"getSubItems", "func_150895_a", "getRarity", "func_77613_e",
            "getAttachment", "addInformation", "func_77624_a"},
            constant = @Constant(intValue = 5), require = 4)
    private int gctcore$tierCount(int original) {
        return ConductiveTier.MAX_LEVEL + 1;
    }
}
