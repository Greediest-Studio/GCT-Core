package com.smd.gctcore.common.mixin.lycanitesmobs;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import com.lycanitesmobs.core.spawner.MobSpawn;
import com.smd.gctcore.common.integration.lycanitesmobs.CreatureSpawnAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = MobSpawn.class, remap = false)
abstract class MixinMobSpawn implements CreatureSpawnAttributes.SpawnDefinition {
    @Shadow protected double mobSizeScale;
    @Shadow protected int subspecies;
    @Shadow protected int variant;
    @Shadow protected int mobLevel;

    @Override
    public void gctcore$prepareCreature(BaseCreatureEntity creature) {
        // The original onSpawned suppresses firstSpawn when any of these overrides is set.
        boolean useFirstSpawnDefaults = !(mobSizeScale > -1.0D || subspecies >= 0 || variant >= 0);
        ((CreatureSpawnAttributes) creature).gctcore$prepareSpawnAttributes(
                useFirstSpawnDefaults, subspecies, variant, mobLevel);
    }

    @WrapWithCondition(method = "onSpawned", at = {
            @At(value = "INVOKE", target = "Lcom/lycanitesmobs/core/entity/BaseCreatureEntity;setSubspecies(I)V"),
            @At(value = "INVOKE", target = "Lcom/lycanitesmobs/core/entity/BaseCreatureEntity;applyVariant(I)V"),
            @At(value = "INVOKE", target = "Lcom/lycanitesmobs/core/entity/BaseCreatureEntity;addLevel(I)V")
    }, require = 3)
    private boolean gctcore$applyUnpreparedOverride(BaseCreatureEntity creature, int value) {
        return !((CreatureSpawnAttributes) creature).gctcore$hasPreparedSpawnAttributes();
    }
}
