package com.smd.gctcore.common.items;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import com.smd.gctcore.Tags;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import thecodewarrior.hooked.client.KeyBinds;

import javax.annotation.Nullable;
import java.util.List;

public final class VoidHookItem extends Item implements IBauble {
    public VoidHookItem() {
        setRegistryName(Tags.MOD_ID, "void_hook");
        setTranslationKey(Tags.MOD_ID + ".void_hook");
        setCreativeTab(CreativeTabs.TOOLS);
        setMaxStackSize(1);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        super.addInformation(stack, world, tooltip, flag);
        tooltip.add(I18n.format("tooltip.gctcore.void_hook.info"));

        if (GuiScreen.isShiftKeyDown()) {
            String fireKey = KeyBinds.INSTANCE.getKeyFire().getDisplayName();
            String controls = I18n.format("tooltip.hooked:hook_iron.controls", fireKey);
            for (String line : controls.split("\\\\n")) {
                tooltip.add("- " + line);
            }
        } else {
            tooltip.add(I18n.format("tooltip.hooked.showControls"));
        }
    }

    @Override
    public BaubleType getBaubleType(ItemStack stack) {
        return BaubleType.TRINKET;
    }
}
