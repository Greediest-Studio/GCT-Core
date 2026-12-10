package com.smd.gctcore.common.mixin.thermalcultivation;

import cofh.core.util.helpers.RecipeHelper;
import cofh.thermalcultivation.item.ItemWateringCan;
import cofh.thermalfoundation.item.ItemFertilizer;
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

@Mixin(value = ItemWateringCan.class, remap = false)
abstract class MixinWateringCanTier {
    @Shadow(remap = false) @Final public static int[] CAPACITY;

    @Invoker(value = "addEntryItem", remap = false)
    abstract ItemStack gctcore$addTier(int metadata, String name, int capacity, int chance, int radius, EnumRarity rarity);

    @Inject(method = "preInit", at = @At("RETURN"), require = 1)
    private void gctcore$registerTiers(CallbackInfoReturnable<Boolean> cir) {
        int resonant = ConductiveTier.RESONANT;
        for (ConductiveTier tier : ConductiveTier.values()) {
            int step = tier.level - resonant;
            gctcore$addTier(tier.level, "standard" + tier.level,
                    tier.scaleCapacity(CAPACITY[resonant]), 80 + 5 * step, 5, EnumRarity.RARE);
        }
    }

    @Inject(method = "initialize", at = @At("RETURN"), require = 1)
    private void gctcore$registerRecipes(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) return;
        Item item = (Item) (Object) this;
        for (ConductiveTier tier : ConductiveTier.values()) {
            ItemStack output = new ItemStack(item, 1, tier.level);
            ItemStack previous = new ItemStack(item, 1, tier.level - 1);
            RecipeHelper.addShapedUpgradeRecipe(output, " R ", "IXI", "RYR",
                    'R', ItemFertilizer.fertilizerFlux, 'Y', "nugget" + tier.secondary,
                    'I', "ingot" + tier.primary, 'X', previous);
            RecipeHelper.addColorRecipe(output, output, "dye");
            RecipeHelper.addColorRemoveRecipe(output, output);
        }
    }
}
