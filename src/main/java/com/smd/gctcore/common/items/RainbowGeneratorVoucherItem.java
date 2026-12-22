package com.smd.gctcore.common.items;

import com.smd.gctcore.Tags;
import com.smd.gctcore.common.config.GCTCompatConfig;
import com.smd.gctcore.common.world.RainbowGeneratorClaimData;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.ItemHandlerHelper;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Consumable voucher which gives an Extra Utilities 2 rainbow generator.
 */
public final class RainbowGeneratorVoucherItem extends Item {

    private static final ResourceLocation RAINBOW_GENERATOR =
            new ResourceLocation("extrautils2", "rainbowgenerator");

    public RainbowGeneratorVoucherItem() {
        setRegistryName("rainbow_generator_voucher");
        setTranslationKey(Tags.MOD_ID + ".rainbow_generator_voucher");
        setCreativeTab(CreativeTabs.MISC);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack held = player.getHeldItem(hand);
        if (world.isRemote) {
            return new ActionResult<>(EnumActionResult.SUCCESS, held);
        }

        RainbowGeneratorClaimData data = RainbowGeneratorClaimData.get(world);
        int maximumUses = GCTCompatConfig.rainbowGeneratorVoucher.maximumGeneratorsPerPlayer;
        int used = data.getUses(player.getUniqueID());
        if (used >= maximumUses) {
            player.sendStatusMessage(
                    new TextComponentTranslation(
                            "message.gctcore.rainbow_generator_voucher.limit", maximumUses), true);
            return new ActionResult<>(EnumActionResult.FAIL, held);
        }

        Item rewardItem = ForgeRegistries.ITEMS.getValue(RAINBOW_GENERATOR);
        if (rewardItem == null) {
            player.sendStatusMessage(
                    new TextComponentTranslation("message.gctcore.rainbow_generator_voucher.missing"), true);
            return new ActionResult<>(EnumActionResult.FAIL, held);
        }

        ItemStack reward = new ItemStack(rewardItem, 1, 0);
        if (reward.isEmpty()) {
            player.sendStatusMessage(
                    new TextComponentTranslation("message.gctcore.rainbow_generator_voucher.missing"), true);
            return new ActionResult<>(EnumActionResult.FAIL, held);
        }

        // All failure conditions have been checked. The server thread serializes this update.
        if (!data.tryUse(player.getUniqueID(), maximumUses)) {
            player.sendStatusMessage(
                    new TextComponentTranslation(
                            "message.gctcore.rainbow_generator_voucher.limit", maximumUses), true);
            return new ActionResult<>(EnumActionResult.FAIL, held);
        }

        // The voucher is consumed in every game mode, including creative mode.
        held.shrink(1);
        // Inserts into the inventory and drops any remainder at the player's position.
        ItemHandlerHelper.giveItemToPlayer(player, reward);

        int remaining = maximumUses - data.getUses(player.getUniqueID());
        player.sendStatusMessage(
                new TextComponentTranslation(
                        "message.gctcore.rainbow_generator_voucher.success", remaining), true);
        return new ActionResult<>(EnumActionResult.SUCCESS, held);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(I18n.format("tooltip.gctcore.rainbow_generator_voucher.1"));
        tooltip.add(I18n.format(
                "tooltip.gctcore.rainbow_generator_voucher.2",
                GCTCompatConfig.rainbowGeneratorVoucher.maximumGeneratorsPerPlayer));
    }
}
