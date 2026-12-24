package com.smd.gctcore.common.mixin.lycanitesmobs;

import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import com.lycanitesmobs.core.info.CreatureConfig;
import com.lycanitesmobs.core.info.CreatureManager;
import com.smd.gctcore.common.integration.lycanitesmobs.CreatureSpawnAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BaseCreatureEntity.class, remap = false)
abstract class MixinBaseCreatureSpawn implements CreatureSpawnAttributes {
    @Unique
    private boolean gctcore$spawnAttributesPrepared;

    @Override
    public void gctcore$prepareNaturalSpawnAttributes() {
        BaseCreatureEntity creature = (BaseCreatureEntity) (Object) this;
        if (creature.firstSpawn && !creature.hasPetEntry() && !creature.isMinion()) {
            gctcore$prepareSpawnAttributes(true, -1, -1, 0);
        }
    }

    @Override
    public boolean gctcore$hasPreparedSpawnAttributes() {
        return gctcore$spawnAttributesPrepared;
    }

    @Override
    public void gctcore$prepareSpawnAttributes(boolean useFirstSpawnDefaults, int subspecies, int variant, int bonusLevel) {
        if (gctcore$spawnAttributesPrepared) return;

        BaseCreatureEntity creature = (BaseCreatureEntity) (Object) this;
        if (subspecies >= 0) creature.setSubspecies(subspecies);
        if (variant >= 0) creature.setVariant(variant);

        boolean useDefaults = useFirstSpawnDefaults && !creature.hasPetEntry() && !creature.isMinion();
        if (bonusLevel > 0) {
            // MobSpawn adds this to the current level and suppresses the normal starting-level roll.
            creature.setLevel(creature.getLevel() + bonusLevel);
            creature.needsInitialLevel = false;
        } else if (useDefaults && creature.needsInitialLevel) {
            creature.setLevel(creature.getStartingLevel());
            creature.needsInitialLevel = false;
        }

        if (useDefaults) {
            CreatureConfig config = CreatureManager.getInstance().config;
            if (creature.getSubspeciesIndex() == 0 && creature.getVariantIndex() == 0) {
                creature.getRandomSubspecies();
                if (config.variantSpawn && !creature.creatureInfo.creatureSpawn.disableVariants) {
                    creature.getRandomVariant();
                }
            }
            if (creature.sizeScale == 1.0D && config.randomSizes) creature.getRandomSize();
        }

        creature.refreshAttributes();
        gctcore$spawnAttributesPrepared = true;
    }

    // Keep firstSpawn bookkeeping, pet synchronization and subclass callbacks at their original time.
    @Inject(method = "onFirstSpawn", at = @At(value = "FIELD", target =
            "Lcom/lycanitesmobs/core/entity/BaseCreatureEntity;needsInitialLevel:Z"), cancellable = true, require = 1)
    private void gctcore$skipPreparedAttributes(CallbackInfo ci) {
        if (gctcore$spawnAttributesPrepared) {
            gctcore$spawnAttributesPrepared = false;
            ci.cancel();
        }
    }
}
