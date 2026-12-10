package com.smd.gctcore.common.mixin.thermalexpansion.conductive;

import com.smd.gctcore.common.integration.thermalexpansion.ConductiveTier;
import com.smd.gctcore.common.integration.thermalexpansion.ThermalExpansionIntegration;
import cofh.thermalexpansion.block.ItemBlockTEBase;
import cofh.thermalexpansion.block.dynamo.BlockDynamo;
import cofh.thermalexpansion.block.machine.BlockMachine;
import cofh.thermalexpansion.block.storage.BlockCache;
import cofh.thermalexpansion.block.storage.BlockCell;
import cofh.thermalexpansion.block.storage.BlockStrongbox;
import cofh.thermalexpansion.block.storage.BlockTank;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.LinkedHashSet;
import java.util.Set;

@Mixin(value = {BlockMachine.class, BlockDynamo.class, BlockTank.class, BlockCell.class,
        BlockCache.class, BlockStrongbox.class}, remap = false)
abstract class MixinCreativeTierStacks {
    @Inject(method = {"getSubBlocks", "func_149666_a"}, at = @At("RETURN"), require = 1)
    private void gctcore$conductiveCreativeStacks(CreativeTabs tab, NonNullList<ItemStack> stacks, CallbackInfo ci) {
        Item item = Item.getItemFromBlock((Block) (Object) this);
        if (!(item instanceof ItemBlockTEBase)) return;
        ThermalExpansionIntegration.ensureTierTablesConfigured();
        Set<Integer> types = new LinkedHashSet<>();
        for (ItemStack stack : stacks) {
            if (stack.getItem() == item) types.add(stack.getMetadata());
        }
        ItemBlockTEBase leveled = (ItemBlockTEBase) item;
        for (int metadata : types) {
            for (ConductiveTier tier : ConductiveTier.values()) {
                stacks.add(leveled.setDefaultTag(new ItemStack(item, 1, metadata), tier.level));
            }
        }
    }
}
