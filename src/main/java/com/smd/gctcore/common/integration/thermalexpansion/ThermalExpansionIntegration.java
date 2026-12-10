package com.smd.gctcore.common.integration.thermalexpansion;

import cofh.api.item.IUpgradeItem.UpgradeType;
import cofh.core.block.TileAugmentableSecure;
import cofh.core.util.helpers.RecipeHelper;
import cofh.thermalexpansion.block.ItemBlockTEBase;
import cofh.thermalexpansion.block.dynamo.BlockDynamo;
import cofh.thermalexpansion.block.dynamo.TileDynamoBase;
import cofh.thermalexpansion.block.machine.BlockMachine;
import cofh.thermalexpansion.block.machine.TileCharger;
import cofh.thermalexpansion.block.machine.TileMachineBase;
import cofh.thermalexpansion.block.storage.BlockCache;
import cofh.thermalexpansion.block.storage.BlockCell;
import cofh.thermalexpansion.block.storage.BlockStrongbox;
import cofh.thermalexpansion.block.storage.BlockTank;
import cofh.thermalexpansion.block.storage.TileCache;
import cofh.thermalexpansion.block.storage.TileCell;
import cofh.thermalexpansion.block.storage.TileTank;
import cofh.thermalexpansion.init.TEItems;
import cofh.thermalexpansion.item.ItemCapacitor;
import cofh.thermalexpansion.item.ItemReservoir;
import cofh.thermalexpansion.item.ItemSatchel;
import cofh.thermalfoundation.init.TFItems;
import cofh.thermalfoundation.init.TFProps;
import cofh.thermalfoundation.item.ItemSecurity;
import java.util.Arrays;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** 在热力预初始化后补充等级；物品 ID、元数据和 NBT 继续沿用原实现。 */
public final class ThermalExpansionIntegration {
    private static boolean tierTablesConfigured;

    private ThermalExpansionIntegration() {}

    /**
     * 幂等扩容各 Tile 等级数组。
     * <p>部分模组（如 ThermalDynamics 的 Cover 收集）会在 {@code gctcore} 自己的 {@code preInit}
     * 之前调用 {@code BlockCell.getSubBlocks}，因此需要允许 Mixin 提前触发扩容。
     */
    public static void ensureTierTablesConfigured() {
        if (tierTablesConfigured) return;
        tierTablesConfigured = true;
        configureTransfers();
        configureMachines();
        configureDynamos();
        configureChargers();
        configureTanks();
        configureCells();
        configureCellTransfers();
        configureCaches();
    }

    public static void init() {
        ensureTierTablesConfigured();
        registerCapacitor();
        registerReservoir();
        registerSatchel();
        registerFrame();
        registerUpgrade();
        MinecraftForge.EVENT_BUS.register(new ThermalExpansionIntegration());
    }

    private static void configureTransfers() {
        TileAugmentableSecure.FLUID_TRANSFER = ConductiveTier.extend(TileAugmentableSecure.FLUID_TRANSFER);
        TileAugmentableSecure.ITEM_TRANSFER = ConductiveTier.extend(TileAugmentableSecure.ITEM_TRANSFER);
        for (ConductiveTier tier : ConductiveTier.values()) {
            TileAugmentableSecure.FLUID_TRANSFER[tier.level] = 10000 + 5000 * (tier.level - ConductiveTier.RESONANT);
            TileAugmentableSecure.ITEM_TRANSFER[tier.level] = 64;
        }
    }

    private static void configureMachines() {
        TileMachineBase.POWER_SCALING = ConductiveTier.extend(TileMachineBase.POWER_SCALING);
        TileMachineBase.ENERGY_SCALING = ConductiveTier.extend(TileMachineBase.ENERGY_SCALING);
        TileMachineBase.NUM_AUGMENTS = Arrays.copyOf(TileMachineBase.NUM_AUGMENTS, ConductiveTier.MAX_LEVEL + 1);
        for (ConductiveTier tier : ConductiveTier.values()) {
            TileMachineBase.POWER_SCALING[tier.level] = TileMachineBase.POWER_SCALING[ConductiveTier.RESONANT]
                    + 50 * (tier.level - ConductiveTier.RESONANT);
            TileMachineBase.ENERGY_SCALING[tier.level] = TileMachineBase.ENERGY_SCALING[ConductiveTier.RESONANT];
            TileMachineBase.NUM_AUGMENTS[tier.level] = tier.augmentSlots;
        }
    }

    private static void configureDynamos() {
        TileDynamoBase.POWER_SCALING = ConductiveTier.extend(TileDynamoBase.POWER_SCALING);
        TileDynamoBase.numAugments = Arrays.copyOf(TileDynamoBase.numAugments, ConductiveTier.MAX_LEVEL + 1);
        for (ConductiveTier tier : ConductiveTier.values()) {
            TileDynamoBase.POWER_SCALING[tier.level] = TileDynamoBase.POWER_SCALING[ConductiveTier.RESONANT]
                    + 50 * (tier.level - ConductiveTier.RESONANT);
            TileDynamoBase.numAugments[tier.level] = tier.augmentSlots;
        }
    }

    private static void configureChargers() {
        TileCharger.ENERGY_TRANSFER = ConductiveTier.extendCapacities(TileCharger.ENERGY_TRANSFER);
    }

    private static void configureTanks() {
        TileTank.CAPACITY = ConductiveTier.extendCapacities(TileTank.CAPACITY);
    }

    private static void configureCells() {
        TileCell.CAPACITY = ConductiveTier.extendCapacities(TileCell.CAPACITY);
        TileCell.RECV = ConductiveTier.extendCapacities(TileCell.RECV);
        TileCell.SEND = ConductiveTier.extendCapacities(TileCell.SEND);
    }

    private static void configureCellTransfers() {
        TileCell.XFER_SCALE = ConductiveTier.extendCapacities(TileCell.XFER_SCALE);
    }

    private static void configureCaches() {
        TileCache.CAPACITY = ConductiveTier.extendCapacities(TileCache.CAPACITY);
    }

    private static void registerCapacitor() {
        for (ConductiveTier tier : ConductiveTier.values()) {
            TEItems.itemCapacitor.addEntryItem(tier.level, "standard" + tier.level,
                    tier.scaleCapacity(ItemCapacitor.SEND[ConductiveTier.RESONANT]),
                    tier.scaleCapacity(ItemCapacitor.RECV[ConductiveTier.RESONANT]),
                    tier.scaleCapacity(ItemCapacitor.CAPACITY[ConductiveTier.RESONANT]), EnumRarity.RARE);
        }
    }

    private static void registerReservoir() {
        for (ConductiveTier tier : ConductiveTier.values()) {
            TEItems.itemReservoir.addEntryItem(tier.level, "standard" + tier.level,
                    tier.scaleCapacity(ItemReservoir.CAPACITY[ConductiveTier.RESONANT]), EnumRarity.RARE);
        }
    }

    private static void registerSatchel() {
        for (ConductiveTier tier : ConductiveTier.values()) {
            TEItems.itemSatchel.addEntryItem(tier.level, "standard" + tier.level, tier.level, EnumRarity.RARE);
        }
    }

    private static void registerFrame() {
        for (ConductiveTier tier : ConductiveTier.values()) {
            TEItems.itemFrame.addItem(ConductiveTier.frame(tier.level, false), "frameCell" + tier.level, EnumRarity.RARE);
            TEItems.itemFrame.addItem(ConductiveTier.frame(tier.level, true), "frameCell" + tier.level + "Filled", EnumRarity.RARE);
        }
    }

    private static void registerUpgrade() {
        for (ConductiveTier tier : ConductiveTier.values()) {
            int incremental = ConductiveTier.incremental(tier.level);
            int conversion = ConductiveTier.conversion(tier.level);
            TFItems.itemUpgrade.addItem(incremental, "incremental" + tier.level, EnumRarity.RARE);
            TFItems.itemUpgrade.addItem(conversion, "full" + tier.level, EnumRarity.RARE);
            TFItems.itemUpgrade.addUpgradeEntry(incremental, UpgradeType.INCREMENTAL, (byte) tier.level);
            TFItems.itemUpgrade.addUpgradeEntry(conversion, UpgradeType.FULL, (byte) tier.level);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void registerRecipes(RegistryEvent.Register<IRecipe> event) {
        for (ConductiveTier tier : ConductiveTier.values()) {
            registerKits(tier);
            registerPortables(tier);
            if (BlockCell.enable) {
                registerBlock(BlockCell.itemBlock, 0, BlockCell.enableClassicRecipes,
                        BlockCell.enableUpgradeKitCrafting, tier);
            }
            if (BlockTank.enable) {
                registerBlock(BlockTank.itemBlock, 0, BlockTank.enableClassicRecipes,
                        BlockTank.enableUpgradeKitCrafting, tier);
            }
            if (BlockCache.enable) {
                registerBlock(BlockCache.itemBlock, 0, BlockCache.enableClassicRecipes,
                        BlockCache.enableUpgradeKitCrafting, tier);
            }
            if (BlockStrongbox.enable) {
                registerBlock(BlockStrongbox.itemBlock, 0, BlockStrongbox.enableClassicRecipes,
                        BlockStrongbox.enableUpgradeKitCrafting, tier);
            }
            for (BlockDynamo.Type type : BlockDynamo.Type.values()) {
                int metadata = type.getMetadata();
                if (BlockDynamo.enable[metadata]) {
                    registerBlock(BlockDynamo.itemBlock, metadata, TileDynamoBase.enableClassicRecipes,
                            TileDynamoBase.enableUpgradeKitCrafting, tier);
                }
            }
            for (BlockMachine.Type type : BlockMachine.Type.values()) {
                int metadata = type.getMetadata();
                if (BlockMachine.enable[metadata]) {
                    registerBlock(BlockMachine.itemBlock, metadata, BlockMachine.enableClassicRecipes,
                            BlockMachine.enableUpgradeKitCrafting, tier);
                }
            }
        }
    }

    private static void registerKits(ConductiveTier tier) {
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

    private static void registerPortables(ConductiveTier tier) {
        int level = tier.level;
        String ingot = "ingot" + tier.primary;
        String secondaryNugget = "nugget" + tier.secondary;
        if (ItemCapacitor.enable) {
            ItemStack capacitor = new ItemStack(TEItems.itemCapacitor, 1, level);
            RecipeHelper.addShapedUpgradeRecipe(capacitor,
                    " R ", "IXI", "RYR", 'I', ingot, 'R', "dustRedstone", 'Y', "block" + tier.secondary,
                    'X', new ItemStack(TEItems.itemCapacitor, 1, level - 1));
            registerDyeRecipes(capacitor);
        }
        if (ItemReservoir.enable) {
            ItemStack reservoir = new ItemStack(TEItems.itemReservoir, 1, level);
            RecipeHelper.addShapedUpgradeRecipe(reservoir,
                    " R ", "IXI", " Y ", 'I', ingot, 'R', secondaryNugget, 'Y', "ingot" + tier.secondary,
                    'X', new ItemStack(TEItems.itemReservoir, 1, level - 1));
            registerDyeRecipes(reservoir);
        }
        if (ItemSatchel.enable) {
            ItemStack satchel = ItemSatchel.setDefaultInventoryTag(new ItemStack(TEItems.itemSatchel, 1, level));
            RecipeHelper.addShapedUpgradeRecipe(satchel,
                    " R ", "IXI", "R R", 'I', ingot, 'R', secondaryNugget,
                    'X', new ItemStack(TEItems.itemSatchel, 1, level - 1));
            RecipeHelper.addShapelessSecureRecipe(satchel, satchel, ItemSecurity.lock);
            registerDyeRecipes(satchel);
            RecipeHelper.addColorRecipe(satchel, satchel, "dye", "dye");
        }
    }

    private static void registerDyeRecipes(ItemStack stack) {
        RecipeHelper.addColorRecipe(stack, stack, "dye");
        RecipeHelper.addColorRemoveRecipe(stack, stack);
    }

    private static void registerBlock(ItemBlockTEBase item, int metadata, boolean classic,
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
