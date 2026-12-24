package com.smd.gctcore.common.integration.lycanitesmobs;

import com.lycanitesmobs.core.entity.BaseCreatureEntity;

public interface CreatureSpawnAttributes {
    void gctcore$prepareNaturalSpawnAttributes();

    void gctcore$prepareSpawnAttributes(boolean useFirstSpawnDefaults, int subspecies, int variant, int bonusLevel);

    boolean gctcore$hasPreparedSpawnAttributes();

    interface SpawnDefinition {
        void gctcore$prepareCreature(BaseCreatureEntity creature);
    }
}
