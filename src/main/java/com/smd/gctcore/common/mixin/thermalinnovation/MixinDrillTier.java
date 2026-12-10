package com.smd.gctcore.common.mixin.thermalinnovation;

import cofh.core.util.helpers.RecipeHelper;
import cofh.thermalinnovation.item.ItemDrill;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemDrill.class, remap = false)
abstract class MixinDrillTier {
    @Shadow(remap = false) @Final public static int[] HARVEST_LEVEL;
    @Shadow(remap = false) @Final public static float[] EFFICIENCY;
    @Shadow(remap = false) @Final public static float[] ATTACK_DAMAGE;
    @Shadow(remap = false) @Final public static int[] ENCHANTABILITY;
    @Shadow(remap = false) @Final public static int[] CAPACITY;
    @Shadow(remap = false) @Final public static int[] XFER;
    @Shadow(remap = false) @Final public static int[] NUM_MODES;

    @Invoker(value = "addEntryItem", remap = false)
    abstract ItemStack gctcore$addTier(int metadata, String name, int harvest, float efficiency, float damage, int enchantability, int capacity, int transfer, int modes, EnumRarity rarity);

    @Inject(method = "preInit", at = @At("RETURN"), require = 1)
    private void gctcore$registerTiers(CallbackInfoReturnable<Boolean> cir) {
        int resonant = ConductiveTier.RESONANT;
        for (ConductiveTier tier : ConductiveTier.values()) {
            int step = tier.level - resonant;
            gctcore$addTier(tier.level, "standard" + tier.level,
                    HARVEST_LEVEL[resonant], EFFICIENCY[resonant] + 1.5F * step, ATTACK_DAMAGE[resonant] + 0.5F * step, ENCHANTABILITY[resonant], tier.scaleCapacity(CAPACITY[resonant]), tier.scaleCapacity(XFER[resonant]), NUM_MODES[resonant], EnumRarity.RARE);
        }
    }

    @Inject(method = "initialize", at = @At("RETURN"), require = 1)
    private void gctcore$registerRecipes(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) return;
        Item item = (Item) (Object) this;
        for (ConductiveTier tier : ConductiveTier.values()) {
            ItemStack output = new ItemStack(item, 1, tier.level);
            ItemStack previous = new ItemStack(item, 1, tier.level - 1);
            RecipeHelper.addShapedUpgradeRecipe(output, " R ", "IXI", "RGR",
                    'R', "ingot" + tier.secondary, 'G', "block" + tier.primary,
                    'I', "ingot" + tier.primary, 'X', previous);
            RecipeHelper.addColorRecipe(output, output, "dye");
            RecipeHelper.addColorRemoveRecipe(output, output);
        }
    }
}
