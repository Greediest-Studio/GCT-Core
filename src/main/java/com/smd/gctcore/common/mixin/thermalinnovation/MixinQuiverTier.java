package com.smd.gctcore.common.mixin.thermalinnovation;

import cofh.core.util.helpers.RecipeHelper;
import cofh.thermalinnovation.item.ItemQuiver;
import cofh.thermalfoundation.util.TFCrafting;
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

@Mixin(value = ItemQuiver.class, remap = false)
abstract class MixinQuiverTier {
    @Shadow(remap = false) @Final public static int[] CAPACITY_ARROW;
    @Shadow(remap = false) @Final public static int[] CAPACITY_FLUID;

    @Invoker(value = "addEntryItem", remap = false)
    abstract ItemStack gctcore$addTier(int metadata, String name, int arrows, int capacity, EnumRarity rarity);

    @Inject(method = "preInit", at = @At("RETURN"), require = 1)
    private void gctcore$registerTiers(CallbackInfoReturnable<Boolean> cir) {
        int resonant = ConductiveTier.RESONANT;
        for (ConductiveTier tier : ConductiveTier.values()) {
            gctcore$addTier(tier.level, "standard" + tier.level,
                    tier.scaleCapacity(CAPACITY_ARROW[resonant]), tier.scaleCapacity(CAPACITY_FLUID[resonant]), EnumRarity.RARE);
        }
    }

    @Inject(method = "initialize", at = @At("RETURN"), require = 1)
    private void gctcore$registerRecipes(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) return;
        Item item = (Item) (Object) this;
        for (ConductiveTier tier : ConductiveTier.values()) {
            ItemStack output = new ItemStack(item, 1, tier.level);
            ItemStack previous = new ItemStack(item, 1, tier.level - 1);
            RecipeHelper.addShapedUpgradeRecipe(output, " R ", "IXI", "R R",
                    'R', "nugget" + tier.secondary,
                    'I', "ingot" + tier.primary, 'X', previous);
            RecipeHelper.addColorRecipe(output, output, "dye");
            RecipeHelper.addColorRecipe(output, output, "dye", "dye");
            RecipeHelper.addColorRemoveRecipe(output, output);
            TFCrafting.addPotionFillRecipe(output, output, "cofh:potion");
        }
    }
}
