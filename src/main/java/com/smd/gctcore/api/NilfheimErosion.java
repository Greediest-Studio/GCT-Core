package com.smd.gctcore.api;

import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.entity.player.EntityPlayer;

/** Access to a player's authoritative Nilfheim erosion level on the server thread. */
public final class NilfheimErosion {
    private static final String KEY_EROSION = "gctcore:nilfheim_erosion";

    public static final float MAX_VALUE = 2400.0F;

    /** Positive values multiply buildup. Zero and negative values stop buildup. */
    public static final IAttribute EROSION_RESISTANCE = new RangedAttribute(null,
            "gctcore.erosion_resistance", 1.0D, -Double.MAX_VALUE, Double.MAX_VALUE).setShouldWatch(true);

    private NilfheimErosion() {
    }

    public static float getValue(EntityPlayer player) {
        return player.getEntityData().getFloat(KEY_EROSION);
    }

    /**
     * Sets the server-side level, clamped to the range from zero to MAX_VALUE.
     * The erosion handler includes this change in its next HUD update.
     */
    public static void setValue(EntityPlayer player, double value) {
        if (player.world.isRemote) {
            throw new IllegalArgumentException("Nilfheim erosion must be set on the server");
        }
        if (Double.isNaN(value)) {
            throw new IllegalArgumentException("Nilfheim erosion cannot be NaN");
        }
        player.getEntityData().setFloat(KEY_EROSION, (float) Math.max(0.0D, Math.min(MAX_VALUE, value)));
        player.getEntityData().setBoolean("gctcore:nilfheim_erosion_sync_pending", true);
    }

    /** Adds a signed amount and returns the resulting server-side level. */
    public static float addValue(EntityPlayer player, double amount) {
        setValue(player, getValue(player) + amount);
        return getValue(player);
    }

    /** Returns the effective buildup multiplier, including attribute modifiers. */
    public static double getGrowthMultiplier(EntityPlayer player) {
        IAttributeInstance attribute = player.getEntityAttribute(EROSION_RESISTANCE);
        return attribute == null ? EROSION_RESISTANCE.getDefaultValue() : attribute.getAttributeValue();
    }
}
