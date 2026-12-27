package com.smd.gctcore.common.integration.ftbquests;

import com.feed_the_beast.ftblib.lib.item.ItemEntry;
import com.feed_the_beast.ftblib.lib.item.ItemEntryWithCount;
import com.feed_the_beast.ftbquests.quest.loot.RewardTable;
import com.feed_the_beast.ftbquests.quest.reward.Reward;
import com.feed_the_beast.ftbquests.tile.TileLootCrateOpener;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class LootCrateOpening {
    private LootCrateOpening() {}

    public static ItemStack insert(TileLootCrateOpener opener, RewardTable table, ItemStack input,
                                   boolean simulate, Random random, @Nullable EntityPlayerMP player) {
        int totalWeight = AutomatedRewards.availableWeight(table, true, player != null);
        if (totalWeight == 0 || table.lootSize <= 0) return input;
        if (simulate) return ItemStack.EMPTY;

        List<ItemStack> drops = new ArrayList<>();
        List<Reward> rewards = new ArrayList<>();
        int opened = 0;
        // 每个箱子的全部抽取都成功后才入库。失败时退回当前箱子及后续输入。
        crates:
        for (; opened < input.getCount(); opened++) {
            drops.clear();
            rewards.clear();
            for (int i = 0; i < table.lootSize; i++) {
                Reward reward = AutomatedRewards.roll(table, totalWeight, table.emptyWeight, random);
                if (reward == null) continue;
                if (!reward.automatedClaimPre(opener, drops, random, opener.owner, player)) break crates;
                rewards.add(reward);
            }
            for (ItemStack drop : drops) {
                if (!drop.isEmpty()) merge(opener.items, drop);
            }
            for (Reward reward : rewards) {
                reward.automatedClaimPost(opener, opener.owner, player);
            }
        }
        if (opened == 0) return input;
        opener.markDirty();
        return ItemHandlerHelper.copyStackWithSize(input, input.getCount() - opened);
    }

    private static void merge(List<ItemEntryWithCount> items, ItemStack stack) {
        ItemEntry entry = ItemEntry.get(stack);
        for (ItemEntryWithCount stored : items) {
            if (stored.count <= Integer.MAX_VALUE - stack.getCount() && stored.entry.equalsEntry(entry)) {
                stored.count += stack.getCount();
                return;
            }
        }
        items.add(new ItemEntryWithCount(entry, stack.getCount()));
    }
}
