package com.smd.gctcore.common.integration.farmersfuturedelight;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;

public interface RaidSpawnContext {
    WorldServer gctcore$raidWorld();
    BlockPos gctcore$raidCenter();
    double gctcore$minimumSpawnDistance();
    boolean gctcore$isInRaidRange(BlockPos position);
}
