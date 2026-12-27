package com.smd.gctcore.common.integration.ftbquests;

import com.feed_the_beast.ftbquests.quest.loot.RewardTable;
import com.feed_the_beast.ftbquests.quest.loot.WeightedReward;
import com.feed_the_beast.ftbquests.quest.reward.ItemReward;
import com.feed_the_beast.ftbquests.quest.reward.RandomReward;
import com.feed_the_beast.ftbquests.quest.reward.Reward;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Random;
import java.util.Set;

public final class AutomatedRewards {
    private AutomatedRewards() {}

    // ChoiceReward 和 LootReward 也继承 RandomReward，但领取规则不同。
    public static boolean isRandom(@Nullable Object reward) {
        return reward != null && reward.getClass() == RandomReward.class;
    }

    public static int availableWeight(@Nullable RewardTable table, boolean includeEmpty, boolean online) {
        return availableWeight(table, includeEmpty, online, Collections.newSetFromMap(new IdentityHashMap<>()));
    }

    // 预检不消耗随机数，也不因玩家离线而排除某些分支、改变抽取概率。
    private static int availableWeight(@Nullable RewardTable table, boolean includeEmpty, boolean online,
                                       Set<RewardTable> path) {
        if (table == null || table.invalid || !path.add(table)) return 0;
        long total = includeEmpty ? table.emptyWeight : 0;
        if (total < 0) return 0;
        for (WeightedReward entry : table.rewards) {
            Reward reward = entry.reward;
            if (entry.weight == 0) continue;
            if (entry.weight < 0 || reward == null || reward.invalid) return 0;
            total += entry.weight;
            if (reward instanceof RandomReward) {
                if (!isRandom(reward) || availableWeight(((RandomReward) reward).getTable(), false, online, path) == 0) {
                    return 0;
                }
            } else if (reward instanceof ItemReward) {
                if (((ItemReward) reward).item.isEmpty()) return 0;
            } else if (!online) {
                return 0;
            }
        }
        path.remove(table);
        return total > Integer.MAX_VALUE ? 0 : (int) total;
    }

    // 只有开箱时计入空奖权重。随机奖励（包括嵌套表）按 RandomReward.claim 只抽一次。
    @Nullable
    public static Reward roll(RewardTable table, int totalWeight, int emptyWeight, Random random) {
        int index = random.nextInt(totalWeight) - emptyWeight;
        if (index < 0) return null;
        for (WeightedReward entry : table.rewards) {
            index -= entry.weight;
            if (index >= 0) continue;
            if (!isRandom(entry.reward)) return entry.reward;
            RewardTable nested = ((RandomReward) entry.reward).getTable();
            return roll(nested, nested.getTotalWeight(false), 0, random);
        }
        return null;
    }
}
