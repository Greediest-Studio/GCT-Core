package com.smd.gctcore.common.integration.farmersfuturedelight;

import net.minecraft.entity.EntityLiving;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.border.WorldBorder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class RaidSpawnPlacement {
    private static final int SEARCH_RADIUS = 8;
    private static final List<BlockPos> OFFSETS = createSearchOffsets();

    private RaidSpawnPlacement() {}

    public static boolean moveToNearestOpenSpace(EntityLiving entity, RaidSpawnContext raid) {
        World world = entity.world;
        AxisAlignedBB bounds = entity.getEntityBoundingBox();
        BlockPos center = raid.gctcore$raidCenter();
        double minimum = raid.gctcore$minimumSpawnDistance();
        double minimumSquared = minimum * minimum;
        double xFromCenter = entity.posX - (center.getX() + 0.5D);
        double zFromCenter = entity.posZ - (center.getZ() + 0.5D);

        if (!meetsMinimumDistance(xFromCenter, zFromCenter, minimumSquared)) {
            return moveToEdge(entity, bounds, xFromCenter, zFromCenter, minimum);
        }
        if (isOpen(world, bounds)) return true;

        for (BlockPos offset : OFFSETS) {
            if (!meetsMinimumDistance(xFromCenter + offset.getX(), zFromCenter + offset.getZ(), minimumSquared)) {
                continue;
            }
            if (tryPosition(entity, bounds, offset.getX(), offset.getY(), offset.getZ())) return true;
        }
        BlockPos origin = entity.getPosition();
        if (world.isBlockLoaded(origin)) {
            double up = world.getHeight(origin.getX(), origin.getZ()) - entity.posY;
            return up > SEARCH_RADIUS && tryPosition(entity, bounds, 0, up, 0);
        }
        return false;
    }

    private static boolean moveToEdge(EntityLiving entity, AxisAlignedBB bounds, double originX, double originZ,
                                      double minimum) {
        double minimumSquared = minimum * minimum;
        double maximum = minimum + SEARCH_RADIUS;
        double maximumSquared = maximum * maximum;
        List<BlockPos> columns = new ArrayList<>();
        int maxX = (int) Math.floor(maximum - originX);
        for (int x = (int) Math.ceil(-maximum - originX); x <= maxX; x++) {
            double xFromCenter = originX + x;
            double xSquared = xFromCenter * xFromCenter;
            double outerZ = Math.sqrt(maximumSquared - xSquared);
            double innerZ = Math.sqrt(Math.max(0, minimumSquared - xSquared));
            int maxZ = (int) Math.floor(outerZ - originZ);
            for (int z = (int) Math.ceil(-outerZ - originZ); z <= maxZ; z++) {
                double zFromCenter = originZ + z;
                if (Math.abs(zFromCenter) < innerZ) {
                    z = (int) Math.ceil(innerZ - originZ) - 1;
                    continue;
                }
                if (meetsMinimumDistance(xFromCenter, zFromCenter, minimumSquared)) {
                    columns.add(new BlockPos(x, 0, z));
                }
            }
        }
        columns.sort(Comparator.comparingDouble(pos -> pos.distanceSq(BlockPos.ORIGIN)));

        World world = entity.world;
        for (BlockPos offset : columns) {
            int x = offset.getX();
            int z = offset.getZ();
            BlockPos column = new BlockPos(entity.posX + x, entity.posY, entity.posZ + z);
            if (!world.getWorldBorder().contains(column) || !world.isBlockLoaded(column)) continue;
            if (tryPosition(entity, bounds, x, 0, z)) return true;
            for (int y = 1; y <= SEARCH_RADIUS; y++) {
                if (tryPosition(entity, bounds, x, y, z) || tryPosition(entity, bounds, x, -y, z)) return true;
            }
            double surface = world.getHeight(column.getX(), column.getZ()) - entity.posY;
            if (Math.abs(surface) > SEARCH_RADIUS && tryPosition(entity, bounds, x, surface, z)) return true;
        }
        return false;
    }

    private static boolean meetsMinimumDistance(double x, double z, double minimumSquared) {
        return x * x + z * z >= minimumSquared;
    }

    private static boolean tryPosition(EntityLiving entity, AxisAlignedBB bounds, int x, double y, int z) {
        if (!isOpen(entity.world, bounds.offset(x, y, z))) return false;
        entity.setPosition(entity.posX + x, entity.posY + y, entity.posZ + z);
        return true;
    }

    private static boolean isOpen(World world, AxisAlignedBB bounds) {
        WorldBorder border = world.getWorldBorder();
        if (bounds.minX < border.minX() || bounds.maxX > border.maxX()
                || bounds.minZ < border.minZ() || bounds.maxZ > border.maxZ()) return false;

        BlockPos min = new BlockPos(bounds.minX, bounds.minY, bounds.minZ);
        BlockPos max = new BlockPos(Math.nextDown(bounds.maxX), Math.nextDown(bounds.maxY), Math.nextDown(bounds.maxZ));
        return !world.isOutsideBuildHeight(min) && !world.isOutsideBuildHeight(max)
                && world.isAreaLoaded(min, max, false)
                && !world.collidesWithAnyBlock(bounds) && !world.containsAnyLiquid(bounds);
    }

    private static List<BlockPos> createSearchOffsets() {
        List<BlockPos> offsets = new ArrayList<>();
        for (int y = SEARCH_RADIUS; y >= -SEARCH_RADIUS; y--) {
            for (int x = -SEARCH_RADIUS; x <= SEARCH_RADIUS; x++) {
                for (int z = -SEARCH_RADIUS; z <= SEARCH_RADIUS; z++) {
                    int distanceSquared = x * x + y * y + z * z;
                    if (distanceSquared > 0 && distanceSquared <= SEARCH_RADIUS * SEARCH_RADIUS) {
                        offsets.add(new BlockPos(x, y, z));
                    }
                }
            }
        }
        offsets.sort(Comparator.comparingDouble(pos -> pos.distanceSq(BlockPos.ORIGIN)));
        return offsets;
    }
}
