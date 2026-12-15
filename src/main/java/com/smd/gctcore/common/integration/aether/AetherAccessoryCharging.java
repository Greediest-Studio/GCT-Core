package com.smd.gctcore.common.integration.aether;

import com.gildedgames.the_aether.api.AetherAPI;
import com.gildedgames.the_aether.api.player.IPlayerAether;
import com.gildedgames.the_aether.api.player.util.IAccessoryInventory;
import net.minecraft.entity.player.EntityPlayer;

import javax.annotation.Nullable;

public final class AetherAccessoryCharging {
    private AetherAccessoryCharging() {}

    @Nullable
    public static IAccessoryInventory getInventory(EntityPlayer player) {
        if (player.world.isRemote || AetherAPI.AETHER_PLAYER == null) {
            return null;
        }
        IPlayerAether aether = AetherAPI.getInstance().get(player);
        return aether == null ? null : aether.getAccessoryInventory();
    }
}
