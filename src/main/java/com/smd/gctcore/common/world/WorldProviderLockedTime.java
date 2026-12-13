package com.smd.gctcore.common.world;

import com.smd.gctcore.gctcore;
import net.minecraft.world.WorldProvider;

public abstract class WorldProviderLockedTime extends WorldProvider {

    public static final long DAY_LENGTH = 24000L;

    private final long frozenTimeOfDay;
    private boolean timeLocked = true;
    private int dayOffset;
    private boolean dayOffsetLoaded;
    private boolean dayOffsetPersistenceUnavailable;

    protected WorldProviderLockedTime(long frozenTimeOfDay) {
        this.frozenTimeOfDay = frozenTimeOfDay;
    }
    public long getFrozenTimeOfDay() {
        return frozenTimeOfDay;
    }

    public int getDayOffset() {
        if (!dayOffsetLoaded) {
            TimeLockedDimensionData data = getDayOffsetData();
            if (data != null) {
                this.dayOffset = data.getDayOffset(getDimension());
                this.dayOffsetLoaded = true;
            }
        }
        return dayOffset;
    }

    public void setDayOffset(int dayOffset) {
        this.dayOffset = Math.max(0, dayOffset);
        this.dayOffsetLoaded = true;
        TimeLockedDimensionData data = getDayOffsetData();
        if (data != null) {
            data.setDayOffset(getDimension(), this.dayOffset);
        }
    }

    private TimeLockedDimensionData getDayOffsetData() {
        if (world == null || world.isRemote || dayOffsetPersistenceUnavailable) {
            return null;
        }
        try {
            return TimeLockedDimensionData.get(world);
        } catch (NoClassDefFoundError error) {
            if (!"com/smd/gctcore/common/world/TimeLockedDimensionData".equals(error.getMessage())) {
                throw error;
            }
            dayOffsetPersistenceUnavailable = true;
            gctcore.LOGGER.warn("TimeLockedDimensionData unavailable for dimension {}. Day offsets will only be kept in memory.",
                    getDimension(), error);
            return null;
        }
    }

    public int getDayNumber() {
        return getDayOffset() + 1;
    }

    public boolean isTimeLocked() {
        return timeLocked;
    }

    public void setTimeLocked(boolean timeLocked) {
        this.timeLocked = timeLocked;
    }

    public boolean isFrozenDaytime() {
        return frozenTimeOfDay % DAY_LENGTH < 12000L;
    }

    @Override
    public long getWorldTime() {
        if (!timeLocked) {
            return world.getWorldInfo().getWorldTime();
        }
        return frozenTimeOfDay + (long) getDayOffset() * DAY_LENGTH;
    }
}
