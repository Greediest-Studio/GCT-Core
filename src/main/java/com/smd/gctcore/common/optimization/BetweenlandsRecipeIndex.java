package com.smd.gctcore.common.optimization;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Generic O(1) by-{@link Item} index for linear recipe lists (used by TheBetweenlands recipe
 * registries invoked on every item tooltip). Preserves exact original list priority order even
 * when dynamic/custom fallback recipes are present, and auto-detects external list mutations.
 */
public final class BetweenlandsRecipeIndex<T> {

    public static final class Indexed<T> {
        public final int order;
        public final T recipe;

        public Indexed(int order, T recipe) {
            this.order = order;
            this.recipe = recipe;
        }
    }

    private final IdentityHashMap<Item, List<Indexed<T>>> byItem;
    private final List<Indexed<T>> fallback;
    private final List<T> source;
    private final long version;
    private final Object[] snapshot;

    private static volatile Predicate<ItemStack> pestleMightMatchHook;

    public static void setPestleMightMatchHook(Predicate<ItemStack> hook) {
        pestleMightMatchHook = hook;
    }

    public static boolean mightMatchPestleInput(ItemStack stack) {
        Predicate<ItemStack> hook = pestleMightMatchHook;
        return hook == null || hook.test(stack);
    }

    private BetweenlandsRecipeIndex(IdentityHashMap<Item, List<Indexed<T>>> byItem,
                                    List<Indexed<T>> fallback,
                                    List<T> source) {
        this.byItem = byItem;
        this.fallback = fallback;
        this.source = source;
        this.version = source instanceof VersionedRecipeList ? ((VersionedRecipeList<?>) source).getVersion() : -1;
        this.snapshot = source instanceof VersionedRecipeList ? null : source.toArray();
    }

    public boolean matchesList(List<T> list) {
        if (list != this.source) {
            return false;
        }
        if (list instanceof VersionedRecipeList) {
            return ((VersionedRecipeList<?>) list).getVersion() == this.version;
        }
        // 未包装的外部列表仍需逐项比较，不能只检查长度和首尾。
        if (list.size() != this.snapshot.length) {
            return false;
        }
        for (int i = 0; i < this.snapshot.length; i++) {
            if (list.get(i) != this.snapshot[i]) {
                return false;
            }
        }
        return true;
    }

    public boolean mightMatch(ItemStack stack) {
        if (!this.fallback.isEmpty()) {
            return true;
        }
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return this.byItem.containsKey(stack.getItem());
    }

    public T findFirst(ItemStack stack, Predicate<T> matcher) {
        List<Indexed<T>> candidates = (stack == null || stack.isEmpty()) ? null : this.byItem.get(stack.getItem());
        List<Indexed<T>> fb = this.fallback;
        if (candidates == null && fb.isEmpty()) {
            return null;
        }
        if (fb.isEmpty()) {
            for (int i = 0, len = candidates.size(); i < len; i++) {
                T recipe = candidates.get(i).recipe;
                if (matcher.test(recipe)) {
                    return recipe;
                }
            }
            return null;
        }
        if (candidates == null) {
            for (int i = 0, len = fb.size(); i < len; i++) {
                T recipe = fb.get(i).recipe;
                if (matcher.test(recipe)) {
                    return recipe;
                }
            }
            return null;
        }
        int ci = 0, fi = 0;
        int cLen = candidates.size(), fLen = fb.size();
        while (ci < cLen || fi < fLen) {
            Indexed<T> next;
            if (fi >= fLen || (ci < cLen && candidates.get(ci).order < fb.get(fi).order)) {
                next = candidates.get(ci++);
            } else {
                next = fb.get(fi++);
            }
            if (matcher.test(next.recipe)) {
                return next.recipe;
            }
        }
        return null;
    }

    /**
     * Builds an index where {@code itemExtractor} returns the single concrete input {@link Item}
     * for standard recipes, or {@code null} for dynamic/custom recipes that must go into fallback.
     */
    public static <T> BetweenlandsRecipeIndex<T> buildSingleItem(List<T> list, Function<T, Item> itemExtractor) {
        int size = list.size();
        IdentityHashMap<Item, List<Indexed<T>>> byItem = new IdentityHashMap<>(Math.max(16, size * 2));
        List<Indexed<T>> fallback = null;
        for (int i = 0; i < size; i++) {
            T recipe = list.get(i);
            if (recipe == null) {
                continue;
            }
            Indexed<T> entry = new Indexed<>(i, recipe);
            Item key = itemExtractor.apply(recipe);
            if (key != null) {
                List<Indexed<T>> bucket = byItem.get(key);
                if (bucket == null) {
                    bucket = new ArrayList<>(2);
                    byItem.put(key, bucket);
                }
                bucket.add(entry);
            } else {
                if (fallback == null) {
                    fallback = new ArrayList<>(4);
                }
                fallback.add(entry);
            }
        }
        return new BetweenlandsRecipeIndex<>(byItem, fallback != null ? fallback : Collections.emptyList(), list);
    }

    /**
     * Builds an index where each recipe may reference multiple input {@link Item}s (e.g. SteepingPot).
     * Returning {@code null} places the recipe in fallback; returning an empty list means the recipe
     * cannot match any non-empty stack.
     */
    public static <T> BetweenlandsRecipeIndex<T> buildMultiItem(List<T> list, Function<T, List<Item>> itemsExtractor) {
        int size = list.size();
        IdentityHashMap<Item, List<Indexed<T>>> byItem = new IdentityHashMap<>(Math.max(16, size * 2));
        List<Indexed<T>> fallback = null;
        for (int i = 0; i < size; i++) {
            T recipe = list.get(i);
            if (recipe == null) {
                continue;
            }
            Indexed<T> entry = new Indexed<>(i, recipe);
            List<Item> keys = itemsExtractor.apply(recipe);
            if (keys == null) {
                if (fallback == null) {
                    fallback = new ArrayList<>(4);
                }
                fallback.add(entry);
            } else {
                for (int j = 0, jLen = keys.size(); j < jLen; j++) {
                    Item key = keys.get(j);
                    if (key == null) {
                        continue;
                    }
                    List<Indexed<T>> bucket = byItem.get(key);
                    if (bucket == null) {
                        bucket = new ArrayList<>(2);
                        byItem.put(key, bucket);
                    }
                    if (bucket.isEmpty() || bucket.get(bucket.size() - 1) != entry) {
                        bucket.add(entry);
                    }
                }
            }
        }
        return new BetweenlandsRecipeIndex<>(byItem, fallback != null ? fallback : Collections.emptyList(), list);
    }
}
