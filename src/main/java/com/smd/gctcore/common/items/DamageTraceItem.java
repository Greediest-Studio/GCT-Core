package com.smd.gctcore.common.items;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import com.smd.gctcore.Tags;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public final class DamageTraceItem extends Item implements IBauble {
    public DamageTraceItem() {
        setRegistryName(Tags.MOD_ID, "damage_trace");
        setTranslationKey(Tags.MOD_ID + ".damage_trace");
        setCreativeTab(CreativeTabs.TOOLS);
        setMaxStackSize(1);
    }

    @Override
    public BaubleType getBaubleType(ItemStack stack) {
        return BaubleType.TRINKET;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(I18n.format("tooltip.gctcore.damage_trace"));
    }
}
