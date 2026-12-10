package com.smd.gctcore.common.optimization;

import com.enderio.core.common.util.NNList;
import crazypants.enderio.base.recipe.sagmill.GrindingBall;
import net.minecraft.item.Item;

import java.util.IdentityHashMap;
import java.util.List;

/** 索引辅助类型放在 Mixin 包外，供转换后的目标类直接访问。 */
public final class SagMillBallIndex {

    public static final class IndexedBall {
        public final int order;
        public final GrindingBall ball;

        public IndexedBall(int order, GrindingBall ball) {
            this.order = order;
            this.ball = ball;
        }
    }

    public final IdentityHashMap<Item, List<IndexedBall>> byItem;
    public final List<IndexedBall> fallback;
    private final int size;
    private final GrindingBall first;
    private final GrindingBall last;

    public SagMillBallIndex(IdentityHashMap<Item, List<IndexedBall>> byItem,
                           List<IndexedBall> fallback,
                           int size,
                           GrindingBall first,
                           GrindingBall last) {
        this.byItem = byItem;
        this.fallback = fallback;
        this.size = size;
        this.first = first;
        this.last = last;
    }

    public boolean matches(NNList<GrindingBall> list) {
        int currentSize = list.size();
        if (currentSize != size) {
            return false;
        }
        return currentSize == 0 || (list.get(0) == first && list.get(currentSize - 1) == last);
    }
}
