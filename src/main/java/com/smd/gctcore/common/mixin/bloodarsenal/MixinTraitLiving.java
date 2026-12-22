package com.smd.gctcore.common.mixin.bloodarsenal;

import WayofTime.bloodmagic.core.data.SoulTicket;
import WayofTime.bloodmagic.util.helper.NetworkHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.modifiers.ModifierNBT;
import slimeknights.tconstruct.library.traits.AbstractTraitLeveled;
import slimeknights.tconstruct.library.utils.TinkerUtil;
import slimeknights.tconstruct.library.utils.ToolHelper;

import java.lang.reflect.Field;

/**
 * Fixes {@link ArithmeticException} ({@code / by zero}) in BloodArsenal's {@code TraitLiving#onUpdate}.
 *
 * <p>Upstream initializes {@code time = 0} and only handles {@code data.level == 1} and {@code 2},
 * even though {@code TraitLiving} is registered with {@code maxLevel = 3}. When stacked to level 3
 * (e.g. on Construct's Armory armor), when the NBT level is outside {@code 1..2}, or when the
 * configured repair interval is {@code <= 0}, {@code world.getWorldTime() % time} throws
 * {@code ArithmeticException: / by zero}.
 */
@Pseudo
@Mixin(targets = "arcaratus.bloodarsenal.compat.tconstruct.TraitLiving", remap = false)
public abstract class MixinTraitLiving extends AbstractTraitLeveled {

    @Unique
    private static boolean gctcore$configResolved;
    @Unique
    private static Field gctcore$valuesField;
    @Unique
    private static Field gctcore$woodUpdateField;
    @Unique
    private static Field gctcore$woodCostField;
    @Unique
    private static Field gctcore$ironUpdateField;
    @Unique
    private static Field gctcore$ironCostField;

    protected MixinTraitLiving(String name, String suffix, int color, int maxLevel, int levels) {
        super(name, suffix, color, maxLevel, levels);
    }

    @Inject(method = "onUpdate", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void gctcore$fixLivingDivideByZero(
            ItemStack tool,
            World world,
            Entity entity,
            int itemSlot,
            boolean isSelected,
            CallbackInfo ci
    ) {
        if (!world.isRemote && tool.isItemDamaged() && entity instanceof EntityPlayer) {
            ModifierNBT data = new ModifierNBT(TinkerUtil.getModifierTag(tool, this.name));
            if (data.level > 0 && gctcore$ensureConfigFields()) {
                int time;
                int cost;
                try {
                    Object values = gctcore$valuesField.get(null);
                    if (values == null) {
                        ci.cancel();
                        return;
                    }
                    if (data.level == 1) {
                        time = gctcore$woodUpdateField.getInt(values);
                        cost = 2 * gctcore$woodCostField.getInt(values);
                    } else {
                        // Level 2 and above (including stacked level 3) use the tier 2 repair config.
                        time = gctcore$ironUpdateField.getInt(values);
                        cost = 2 * gctcore$ironCostField.getInt(values);
                    }
                } catch (IllegalAccessException ignored) {
                    ci.cancel();
                    return;
                }

                if (time > 0) {
                    int safeCost = Math.max(0, cost);
                    EntityPlayer player = (EntityPlayer) entity;
                    if (world.getTotalWorldTime() % (long) time == 0L
                            && random.nextBoolean()
                            && NetworkHelper.getSoulNetwork(player)
                                    .syphonAndDamage(player, SoulTicket.item(tool, world, entity, safeCost))
                                    .isSuccess()) {
                        ToolHelper.healTool(tool, 1, (EntityLivingBase) entity);
                    }
                }
            }
        }
        ci.cancel();
    }

    @Unique
    private static boolean gctcore$ensureConfigFields() {
        if (gctcore$configResolved) {
            return gctcore$valuesField != null;
        }
        gctcore$configResolved = true;
        try {
            Class<?> configClass = Class.forName("arcaratus.bloodarsenal.ConfigHandler");
            Field valuesField = configClass.getField("values");
            Class<?> valuesClass = valuesField.getType();
            gctcore$woodUpdateField = valuesClass.getField("bloodInfusedWoodenToolsRepairUpdate");
            gctcore$woodCostField = valuesClass.getField("bloodInfusedWoodenToolsRepairCost");
            gctcore$ironUpdateField = valuesClass.getField("bloodInfusedIronToolsRepairUpdate");
            gctcore$ironCostField = valuesClass.getField("bloodInfusedIronToolsRepairCost");
            gctcore$valuesField = valuesField;
            return true;
        } catch (ReflectiveOperationException ignored) {
            gctcore$valuesField = null;
            return false;
        }
    }
}
