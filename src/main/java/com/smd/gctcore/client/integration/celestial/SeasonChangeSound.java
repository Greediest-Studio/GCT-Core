package com.smd.gctcore.client.integration.celestial;

import com.smd.gctcore.common.integration.celestial.TileAdvancedCelestial;
import com.smd.gctcore.misc.SoundRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.SoundCategory;

public final class SeasonChangeSound extends MovingSound {
    private final TileAdvancedCelestial tile;
    private final long start;

    public SeasonChangeSound(TileAdvancedCelestial tile) {
        super(SoundRegistry.CELESTIAL_SEASON_CHANGE, SoundCategory.BLOCKS);
        this.tile = tile;
        this.start = tile.getSeasonStart();
        xPosF = tile.getPos().getX() + .5F;
        yPosF = tile.getPos().getY() + .5F;
        zPosF = tile.getPos().getZ() + .5F;
        repeat = true;
        repeatDelay = 0;
    }

    @Override
    public void update() {
        donePlaying = tile.isInvalid() || tile.getWorld() != Minecraft.getMinecraft().world
                || tile.getWorld().getTileEntity(tile.getPos()) != tile
                || start != tile.getSeasonStart() || !tile.isSeasonAnimationPlaying();
    }
}
