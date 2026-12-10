package com.smd.gctcore.common.mixin.thermalinnovation;

import cofh.core.util.helpers.RecipeHelper;
import cofh.thermalinnovation.item.ItemMagnet;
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
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemMagnet.class, remap = false)
abstract class MixinMagnetTier {
    @Shadow(remap = false) @Final public static int[] CAPACITY;
    @Shadow(remap = false) @Final public static int[] XFER;

    @Invoker(value = "addEntryItem", remap = false)
    abstract ItemStack gctcore$addTier(int metadata, String name, int capacity, int transfer, int level, EnumRarity rarity);

    @Redirect(method = "getFilterSize", at = @At(value = "INVOKE",
            target = "Lcofh/thermalinnovation/item/ItemMagnet;getLevel(Lnet/minecraft/item/ItemStack;)I"), require = 1)
    private static int gctcore$filterSizeIndex(ItemStack stack) {
        return Math.min(ConductiveTier.RESONANT, ItemMagnet.getLevel(stack));
    }

    @Inject(method = "preInit", at = @At("RETURN"), require = 1)
    private void gctcore$registerTiers(CallbackInfoReturnable<Boolean> cir) {
        int resonant = ConductiveTier.RESONANT;
        for (ConductiveTier tier : ConductiveTier.values()) {
            gctcore$addTier(tier.level, "standard" + tier.level,
                    tier.scaleCapacity(CAPACITY[resonant]), tier.scaleCapacity(XFER[resonant]), tier.level, EnumRarity.RARE);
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
            RecipeHelper.addColorRemoveRecipe(output, output);
        }
    }
}
