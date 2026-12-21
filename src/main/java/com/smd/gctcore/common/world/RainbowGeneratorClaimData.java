package com.smd.gctcore.common.world;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.util.Constants;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Stores the number of successful rainbow generator voucher uses per player.
 *
 * <p>The data is stored in the overworld's global map storage, so the limit is
 * shared across all dimensions in a save and survives death and relogging.</p>
 */
public final class RainbowGeneratorClaimData extends WorldSavedData {

    public static final String DATA_NAME = "gctcore_rainbow_generator_claims";
    public static final int MAX_USES = 5;

    private final Map<UUID, Integer> uses = new HashMap<>();

    public RainbowGeneratorClaimData() {
        super(DATA_NAME);
    }

    public RainbowGeneratorClaimData(String name) {
        super(name);
    }

    public static RainbowGeneratorClaimData get(World world) {
        if (world.isRemote || world.getMinecraftServer() == null) {
            throw new IllegalStateException("RainbowGeneratorClaimData is server-side only");
        }

        WorldServer overworld = world.getMinecraftServer().getWorld(0);
        if (overworld == null) {
            throw new IllegalStateException("Overworld is unavailable");
        }

        MapStorage storage = overworld.getMapStorage();
        RainbowGeneratorClaimData data = (RainbowGeneratorClaimData) storage.getOrLoadData(
                RainbowGeneratorClaimData.class, DATA_NAME);
        if (data == null) {
            data = new RainbowGeneratorClaimData();
            storage.setData(DATA_NAME, data);
        }
        return data;
    }

    public int getUses(UUID playerId) {
        Integer count = uses.get(playerId);
        return count == null ? 0 : count;
    }

    /**
     * Atomically claims one use on the server thread when the player has uses remaining.
     */
    public boolean tryUse(UUID playerId) {
        int current = getUses(playerId);
        if (current >= MAX_USES) {
            return false;
        }
        uses.put(playerId, current + 1);
        markDirty();
        return true;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        uses.clear();
        NBTTagList players = compound.getTagList("Players", Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < players.tagCount(); i++) {
            NBTTagCompound entry = players.getCompoundTagAt(i);
            try {
                UUID playerId = UUID.fromString(entry.getString("UUID"));
                int count = Math.max(0, Math.min(MAX_USES, entry.getInteger("Uses")));
                if (count > 0) {
                    Integer previous = uses.get(playerId);
                    uses.put(playerId, previous == null ? count : Math.max(previous, count));
                }
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed UUID entries instead of invalidating all saved data.
            }
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        NBTTagList players = new NBTTagList();
        for (Map.Entry<UUID, Integer> value : uses.entrySet()) {
            NBTTagCompound entry = new NBTTagCompound();
            entry.setString("UUID", value.getKey().toString());
            entry.setInteger("Uses", value.getValue());
            players.appendTag(entry);
        }
        compound.setTag("Players", players);
        return compound;
    }
}
