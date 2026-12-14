package com.smd.gctcore.common.items;

import com.smd.gctcore.Tags;
import com.smd.gctcore.gctcore;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Full GC 触发器：右键触发一次真正的 Stop-The-World Full GC（15 秒冷却）。
 * 在启用 {@code -XX:+ExplicitGCInvokesConcurrent} 的 G1GC 环境下依然会绕过并发 GC 限制执行真正的 Full GC。
 */
public class FullGcItem extends Item {

    public static final int COOLDOWN_SECONDS = 15;
    public static final int COOLDOWN_TICKS = COOLDOWN_SECONDS * 20;

    public FullGcItem() {
        setRegistryName("full_gc_trigger");
        setTranslationKey(Tags.MOD_ID + ".full_gc_trigger");
        setCreativeTab(CreativeTabs.MISC);
        setMaxStackSize(1);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (player.getCooldownTracker().hasCooldown(this)) {
            return new ActionResult<>(EnumActionResult.PASS, stack);
        }

        player.getCooldownTracker().setCooldown(this, COOLDOWN_TICKS);
        if (world.isRemote) {
            gctcore.proxy.triggerClientFullGc(player, this);
        } else {
            world.playSound(null, player.posX, player.posY, player.posZ,
                    SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.6F, 1.25F);
        }

        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        tooltip.add(TextFormatting.AQUA + I18n.format("tooltip.gctcore.full_gc_trigger.1"));
        tooltip.add(TextFormatting.GRAY + I18n.format("tooltip.gctcore.full_gc_trigger.2", COOLDOWN_SECONDS));
    }
}
