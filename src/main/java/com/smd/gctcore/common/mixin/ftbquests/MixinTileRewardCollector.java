package com.smd.gctcore.common.mixin.ftbquests;

import com.feed_the_beast.ftbquests.quest.QuestObjectBase;
import com.feed_the_beast.ftbquests.quest.loot.RewardTable;
import com.feed_the_beast.ftbquests.quest.reward.RandomReward;
import com.feed_the_beast.ftbquests.quest.reward.Reward;
import com.feed_the_beast.ftbquests.tile.TileRewardCollector;
import com.smd.gctcore.common.integration.ftbquests.AutomatedRewards;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Random;
import java.util.UUID;

@Mixin(value = TileRewardCollector.class, remap = false)
public abstract class MixinTileRewardCollector {
    @Unique private Reward gctcore$pendingReward;
    @Unique private long gctcore$rollSeed;
    @Unique private Reward gctcore$selectedReward;

    @Inject(method = "lambda$onRightClick$0", at = @At("HEAD"), cancellable = true, require = 1)
    private void gctcore$allowRandomReward(EntityPlayerMP player, QuestObjectBase object,
                                           CallbackInfoReturnable<Boolean> cir) {
        if (AutomatedRewards.isRandom(object)) {
            RandomReward reward = (RandomReward) object;
            cir.setReturnValue(reward.quest.canRepeat
                    && AutomatedRewards.availableWeight(reward.getTable(), false, true) > 0);
        }
    }

    @Redirect(method = {"update", "func_73660_a"}, at = @At(value = "INVOKE",
            target = "Lcom/feed_the_beast/ftbquests/quest/reward/Reward;automatedClaimPre(Lnet/minecraft/tileentity/TileEntity;Ljava/util/List;Ljava/util/Random;Ljava/util/UUID;Lnet/minecraft/entity/player/EntityPlayerMP;)Z"),
            require = 1)
    private boolean gctcore$prepareReward(Reward reward, TileEntity tile, List<ItemStack> items, Random random,
                                         UUID owner, EntityPlayerMP player) {
        if (!AutomatedRewards.isRandom(reward)) {
            gctcore$pendingReward = null;
            gctcore$selectedReward = null;
            return reward.automatedClaimPre(tile, items, random, owner, player);
        }
        RewardTable table = ((RandomReward) reward).getTable();
        int totalWeight = AutomatedRewards.availableWeight(table, false, player != null);
        if (totalWeight == 0) return false;

        // 空间不足时重用本次抽取的种子，避免反复重抽奖励和随机数量。
        if (gctcore$pendingReward != reward) {
            gctcore$pendingReward = reward;
            gctcore$rollSeed = random.nextLong();
        }
        Random roll = new Random(gctcore$rollSeed);
        gctcore$selectedReward = AutomatedRewards.roll(table, totalWeight, 0, roll);
        return gctcore$selectedReward != null
                && gctcore$selectedReward.automatedClaimPre(tile, items, roll, owner, player);
    }

    // Forge 合并堆叠时会原地 grow，试放不能共享真实库存或待领取物品的引用。
    @ModifyArg(method = {"update", "func_73660_a"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/items/ItemStackHandler;setStackInSlot(ILnet/minecraft/item/ItemStack;)V"),
            index = 1, require = 1)
    private ItemStack gctcore$copyInventoryStack(ItemStack stack) {
        return stack.copy();
    }

    @ModifyArg(method = {"update", "func_73660_a"}, at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraftforge/items/ItemHandlerHelper;insertItem(Lnet/minecraftforge/items/IItemHandler;Lnet/minecraft/item/ItemStack;Z)Lnet/minecraft/item/ItemStack;"),
            index = 1, require = 1)
    private ItemStack gctcore$copyRewardStack(ItemStack stack) {
        return stack.copy();
    }

    @Redirect(method = {"update", "func_73660_a"}, at = @At(value = "INVOKE",
            target = "Lcom/feed_the_beast/ftbquests/quest/reward/Reward;automatedClaimPost(Lnet/minecraft/tileentity/TileEntity;Ljava/util/UUID;Lnet/minecraft/entity/player/EntityPlayerMP;)V"),
            require = 1)
    private void gctcore$finishReward(Reward reward, TileEntity tile, UUID owner, EntityPlayerMP player) {
        // 子奖励执行发放回调，原方法仍用外层奖励记录任务领取状态。
        Reward selected = reward == gctcore$pendingReward ? gctcore$selectedReward : reward;
        gctcore$pendingReward = null;
        gctcore$selectedReward = null;
        selected.automatedClaimPost(tile, owner, player);
        tile.markDirty();
    }
}
