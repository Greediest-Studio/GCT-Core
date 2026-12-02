package com.smd.gctcore.common.mixin.bloodmagic;

import WayofTime.bloodmagic.altar.AltarComponent;
import WayofTime.bloodmagic.altar.AltarUtil;
import WayofTime.bloodmagic.altar.ComponentType;
import com.google.common.collect.ImmutableSet;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Set;

@Mixin(value = AltarUtil.class, remap = false)
public abstract class MixinAltarUtil {

    @Unique
    private static final Set<ResourceLocation> gctcore$placeholderRunes = ImmutableSet.of(
            new ResourceLocation("additions", "blood_rune_economy"),
            new ResourceLocation("additions", "blood_rune_purify"),
            new ResourceLocation("additions", "blood_rune_thread"),
            new ResourceLocation("additions", "blood_rune_personal")
    );

    @WrapOperation(method = {"getTier", "getFirstMissingComponent"}, at = @At(value = "INVOKE",
            target = "Ljava/util/List;contains(Ljava/lang/Object;)Z"), require = 2, remap = false)
    private static boolean gctcore$acceptPlaceholderRunes(List<?> validStates, Object state, Operation<Boolean> original,
            @Local AltarComponent component) {
        return original.call(validStates, state)
                || component.getComponent() == ComponentType.BLOODRUNE
                && state instanceof IBlockState
                && gctcore$placeholderRunes.contains(((IBlockState) state).getBlock().getRegistryName());
    }
}
