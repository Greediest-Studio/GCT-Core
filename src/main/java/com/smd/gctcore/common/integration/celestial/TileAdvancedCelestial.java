package com.smd.gctcore.common.integration.celestial;

import codechicken.lib.data.MCDataInput;
import com.brandon3055.brandonscore.lib.datamanager.ManagedBool;
import com.brandon3055.brandonscore.lib.datamanager.ManagedByte;
import com.brandon3055.brandonscore.lib.datamanager.ManagedLong;
import com.brandon3055.draconicevolution.blocks.tileentity.TileCelestialManipulator;
import com.smd.gctcore.client.integration.celestial.SeasonChangeSound;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import sereneseasons.api.season.Season;
import sereneseasons.api.season.SeasonHelper;
import sereneseasons.config.SeasonsConfig;
import sereneseasons.handler.season.SeasonHandler;
import sereneseasons.season.SeasonSavedData;

public final class TileAdvancedCelestial extends TileCelestialManipulator {
    public static final int FIRST_SEASON_MODE = 10;
    public static final int SEASON_COUNT = 12;
    public static final int SEASON_DURATION = 140;
    public static final int SEASON_COST = 384000;
    private static final int SEASON_PACKET = 2;
    private static final int SEASON_TAB_PACKET = 3;

    private final ManagedBool seasonTab =
            register("seasonTab", new ManagedBool(false)).syncViaTile().saveToTile().finish();
    private final ManagedByte seasonTarget =
            register("seasonTarget", new ManagedByte(-1)).syncViaTile().saveToTile().finish();
    private final ManagedLong seasonStart =
            register("seasonStart", new ManagedLong(0)).syncViaTile().saveToTile().finish();
    @SideOnly(Side.CLIENT)
    private SeasonChangeSound seasonSound;

    public boolean isSeasonTabSelected() {
        return seasonTab.value;
    }

    @SideOnly(Side.CLIENT)
    public void selectSeasonTab(boolean selected) {
        seasonTab.value = selected;
        sendPacketToServer(output -> output.writeBoolean(selected), SEASON_TAB_PACKET);
    }

    public int getSeasonTarget() {
        return seasonTarget.value;
    }

    public long getSeasonStart() {
        return seasonStart.value;
    }

    public void requestSeason(int index) {
        sendPacketToServer(output -> output.writeInt(index), SEASON_PACKET);
    }

    public boolean canUse(EntityPlayer player) {
        return world != null && player.world == world && world.getTileEntity(pos) == this
                && player.getDistanceSqToCenter(pos) <= 64;
    }

    @Override
    public void receivePacketFromClient(MCDataInput data, EntityPlayerMP player, int id) {
        if (!canUse(player) || !verifyPlayerPermission(player)) return;
        if (id == SEASON_PACKET) {
            startSeasonChange(data.readInt(), player);
        } else if (id == SEASON_TAB_PACKET) {
            seasonTab.value = data.readBoolean();
            markDirty();
        } else if (id == 1) {
            int mode = data.readInt();
            if (mode >= 0 && mode < FIRST_SEASON_MODE + SEASON_COUNT) {
                rsMode.value = (byte) mode;
            }
        } else {
            super.receivePacketFromClient(data, player, id);
        }
    }

    @Override
    public void handleInteract(String action, EntityPlayer player) {
        if (seasonTarget.value >= 0) {
            message(player, "msg.de.alreadyRunning.txt");
            return;
        }
        super.handleInteract(action, player);
    }

    @Override
    public void onNeighborChange(BlockPos changed) {
        if (world.isRemote) return;
        int mode = rsMode.value;
        if (mode >= 0 && mode < FIRST_SEASON_MODE) {
            super.onNeighborChange(changed);
            return;
        }
        boolean powered = world.isBlockPowered(pos);
        if (powered && !redstoneSignal.value) {
            startSeasonChange(mode - FIRST_SEASON_MODE, null);
        }
        redstoneSignal.value = powered;
    }

    private void startSeasonChange(int index, EntityPlayer player) {
        if (index < 0 || index >= SEASON_COUNT || world.isRemote) return;
        if (ACTIVE.value || seasonTarget.value >= 0) {
            message(player, "msg.de.alreadyRunning.txt");
            return;
        }
        if (!hasSeasons()) {
            message(player, "msg.gctcore.celestial.no_seasons");
            return;
        }
        if (getEnergyStored() < SEASON_COST) {
            if (player != null) {
                player.sendMessage(new TextComponentTranslation("msg.de.insufficientPower.txt")
                        .appendText(" (" + SEASON_COST + " RF)"));
            }
            return;
        }
        energyStorage.modifyEnergyStored(-SEASON_COST);
        seasonStart.value = world.getTotalWorldTime();
        seasonTarget.value = (byte) index;
        markDirty();
    }

    @Override
    public void update() {
        super.update();
        if (world.isRemote) {
            updateSeasonSound();
            return;
        }
        int target = seasonTarget.value;
        if (target < 0 || world.getTotalWorldTime() - seasonStart.value < SEASON_DURATION) {
            return;
        }
        if (target < SEASON_COUNT && hasSeasons()) {
            SeasonSavedData data = SeasonHandler.getSeasonSavedData(world);
            Season.SubSeason season = Season.SubSeason.values()[target];
            data.seasonCycleTicks = SeasonHelper.getSeasonState(world).getSubSeasonDuration() * season.ordinal();
            data.markDirty();
            SeasonHandler.sendSeasonUpdate(world);
        }
        seasonTarget.value = -1;
        markDirty();
    }

    public boolean isSeasonAnimationPlaying() {
        return seasonTarget.value >= 0 && seasonTarget.value < SEASON_COUNT
                && world.getTotalWorldTime() - seasonStart.value < SEASON_DURATION;
    }

    @SideOnly(Side.CLIENT)
    private void updateSeasonSound() {
        if (!isSeasonAnimationPlaying()) {
            seasonSound = null;
        } else if (seasonSound == null || seasonSound.isDonePlaying()) {
            seasonSound = new SeasonChangeSound(this);
            Minecraft.getMinecraft().getSoundHandler().playSound(seasonSound);
        }
    }

    private boolean hasSeasons() {
        return SeasonsConfig.isDimensionWhitelisted(world.provider.getDimension());
    }

    private static void message(EntityPlayer player, String key) {
        if (player != null) player.sendMessage(new TextComponentTranslation(key));
    }
}
