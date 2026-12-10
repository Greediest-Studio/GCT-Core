package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import cofh.core.util.helpers.RecipeHelper;
import cofh.thermalexpansion.block.ItemBlockTEBase;
import cofh.thermalexpansion.block.dynamo.BlockDynamo;
import cofh.thermalexpansion.block.dynamo.TileDynamoBase;
import cofh.thermalexpansion.block.machine.BlockMachine;
import cofh.thermalexpansion.block.storage.BlockCache;
import cofh.thermalexpansion.block.storage.BlockCell;
import cofh.thermalexpansion.block.storage.BlockStrongbox;
import cofh.thermalexpansion.block.storage.BlockTank;
import cofh.thermalexpansion.init.TEBlocks;
import cofh.thermalexpansion.init.TEItems;
import cofh.thermalexpansion.item.ItemCapacitor;
import cofh.thermalexpansion.item.ItemReservoir;
import cofh.thermalexpansion.item.ItemSatchel;
import cofh.thermalfoundation.init.TFItems;
import cofh.thermalfoundation.init.TFProps;
import cofh.thermalfoundation.item.ItemSecurity;
import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import com.smd.gctcore.common.integration.thermalexpansion.TierIngredient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.event.RegistryEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TEBlocks.class, remap = false)
abstract class MixinConductiveRecipes {
    @Inject(method = "registerRecipes", at = @At("RETURN"), require = 1)
    private void gctcore$registerTierRecipes(RegistryEvent.Register<IRecipe> event, CallbackInfo ci) {
        for (ConductiveTier tier : ConductiveTier.values()) {
            gctcore$registerKits(tier);
            gctcore$registerPortables(tier);
            if (BlockCell.enable) {
                gctcore$registerBlock(BlockCell.itemBlock, 0, BlockCell.enableClassicRecipes,
                        BlockCell.enableUpgradeKitCrafting, tier);
            }
            if (BlockTank.enable) {
                gctcore$registerBlock(BlockTank.itemBlock, 0, BlockTank.enableClassicRecipes,
                        BlockTank.enableUpgradeKitCrafting, tier);
            }
            if (BlockCache.enable) {
                gctcore$registerBlock(BlockCache.itemBlock, 0, BlockCache.enableClassicRecipes,
                        BlockCache.enableUpgradeKitCrafting, tier);
            }
            if (BlockStrongbox.enable) {
                gctcore$registerBlock(BlockStrongbox.itemBlock, 0, BlockStrongbox.enableClassicRecipes,
                        BlockStrongbox.enableUpgradeKitCrafting, tier);
            }
            for (BlockDynamo.Type type : BlockDynamo.Type.values()) {
                int metadata = type.getMetadata();
                if (BlockDynamo.enable[metadata]) {
                    gctcore$registerBlock(BlockDynamo.itemBlock, metadata, TileDynamoBase.enableClassicRecipes,
                            TileDynamoBase.enableUpgradeKitCrafting, tier);
                }
            }
            for (BlockMachine.Type type : BlockMachine.Type.values()) {
                int metadata = type.getMetadata();
                if (BlockMachine.enable[metadata]) {
                    gctcore$registerBlock(BlockMachine.itemBlock, metadata, BlockMachine.enableClassicRecipes,
                            BlockMachine.enableUpgradeKitCrafting, tier);
                }
            }
        }
    }

    @Unique
    private static void gctcore$registerKits(ConductiveTier tier) {
        if (TFProps.disableUpgradeItems) return;
        ItemStack incremental = new ItemStack(TFItems.itemUpgrade, 1, ConductiveTier.incremental(tier.level));
        ItemStack conversion = new ItemStack(TFItems.itemUpgrade, 1, ConductiveTier.conversion(tier.level));
        RecipeHelper.addShapedRecipe(incremental, " I ", "IGI", "DID",
                'I', "ingot" + tier.primary, 'G', "block" + tier.secondary, 'D', "nugget" + tier.secondary);

        // Like TF, accept either the preceding conversion kit or the equivalent series of incremental kits.
        for (int prefix = tier.level - 1; prefix >= 1; prefix--) {
            Object[] inputs = new Object[tier.level - prefix + 1];
            int metadata = prefix == 1 ? ConductiveTier.incremental(prefix) : ConductiveTier.conversion(prefix);
            inputs[0] = new ItemStack(TFItems.itemUpgrade, 1, metadata);
            for (int level = prefix + 1; level <= tier.level; level++) {
                inputs[level - prefix] = new ItemStack(TFItems.itemUpgrade, 1, ConductiveTier.incremental(level));
            }
            RecipeHelper.addShapelessRecipe(conversion, inputs);
        }
    }

    @Unique
    private static void gctcore$registerPortables(ConductiveTier tier) {
        int level = tier.level;
        String ingot = "ingot" + tier.primary;
        String secondaryNugget = "nugget" + tier.secondary;
        if (ItemCapacitor.enable) {
            ItemStack capacitor = new ItemStack(TEItems.itemCapacitor, 1, level);
            RecipeHelper.addShapedUpgradeRecipe(capacitor,
                    " R ", "IXI", "RYR", 'I', ingot, 'R', "dustRedstone", 'Y', "block" + tier.secondary,
                    'X', new ItemStack(TEItems.itemCapacitor, 1, level - 1));
            gctcore$registerDyeRecipes(capacitor);
        }
        if (ItemReservoir.enable) {
            ItemStack reservoir = new ItemStack(TEItems.itemReservoir, 1, level);
            RecipeHelper.addShapedUpgradeRecipe(reservoir,
                    " R ", "IXI", " Y ", 'I', ingot, 'R', secondaryNugget, 'Y', "ingot" + tier.secondary,
                    'X', new ItemStack(TEItems.itemReservoir, 1, level - 1));
            gctcore$registerDyeRecipes(reservoir);
        }
        if (ItemSatchel.enable) {
            ItemStack satchel = ItemSatchel.setDefaultInventoryTag(new ItemStack(TEItems.itemSatchel, 1, level));
            RecipeHelper.addShapedUpgradeRecipe(satchel,
                    " R ", "IXI", "R R", 'I', ingot, 'R', secondaryNugget,
                    'X', new ItemStack(TEItems.itemSatchel, 1, level - 1));
            RecipeHelper.addShapelessSecureRecipe(satchel, satchel, ItemSecurity.lock);
            gctcore$registerDyeRecipes(satchel);
            RecipeHelper.addColorRecipe(satchel, satchel, "dye", "dye");
        }
    }

    @Unique
    private static void gctcore$registerDyeRecipes(ItemStack stack) {
        RecipeHelper.addColorRecipe(stack, stack, "dye");
        RecipeHelper.addColorRemoveRecipe(stack, stack);
    }

    @Unique
    private static void gctcore$registerBlock(ItemBlockTEBase item, int metadata, boolean classic,
            boolean craftingKits, ConductiveTier tier) {
        int level = tier.level;
        ItemStack output = item.setDefaultTag(new ItemStack(item, 1, metadata), level);
        TierIngredient previous = new TierIngredient(
                item.setDefaultTag(new ItemStack(item, 1, metadata), level - 1), level - 1);
        if (classic) {
            RecipeHelper.addShapedUpgradeRecipe(output, " I ", "ICI", " I ",
                    'I', "ingot" + tier.primary, 'C', previous);
        } else if (craftingKits && !TFProps.disableUpgradeItems) {
            ItemStack incremental = new ItemStack(TFItems.itemUpgrade, 1, ConductiveTier.incremental(level));
            ItemStack conversion = new ItemStack(TFItems.itemUpgrade, 1, ConductiveTier.conversion(level));
            RecipeHelper.addShapelessUpgradeKitRecipe(output, previous, incremental);
            for (int from = 0; from < level; from++) {
                RecipeHelper.addShapelessUpgradeKitRecipe(output,
                        new TierIngredient(item.setDefaultTag(new ItemStack(item, 1, metadata), from), from),
                        conversion);
            }
        }
    }
}
