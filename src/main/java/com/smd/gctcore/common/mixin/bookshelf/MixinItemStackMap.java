package com.smd.gctcore.common.mixin.bookshelf;

import com.smd.gctcore.common.optimization.ItemStackMapViews;
import net.darkhax.bookshelf.lib.ItemStackMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Indexes {@link ItemStackMap} entries by {@link Item} whenever the map's comparator
 * requires {@code entry.getItem() == query.getItem()} (Bookshelf built-in comparators
 * and ItemStages {@code StageCompare}), reducing {@code get}/{@code containsKey}/{@code remove}
 * from O(N) full-map scans to O(1) bucket lookups while preserving exact {@link HashMap}
 * iteration-order semantics and view-mutation invalidation.
 */
@Pseudo
@Mixin(value = ItemStackMap.class, remap = false)
public abstract class MixinItemStackMap<T> extends HashMap<ItemStack, T> {

    @Shadow
    @Final
    private ItemStackMap.IStackComparator comparator;

    @Unique
    private transient int gctcore$itemIndexedState; // 0 = unknown, 1 = yes, -1 = no

    @Unique
    private transient IdentityHashMap<Item, List<ItemStack>> gctcore$itemIndex;

    @Unique
    private transient int gctcore$indexedSize = -1;

    @Unique
    private transient boolean gctcore$indexDirty = true;

    @Unique
    private transient boolean gctcore$orderDirty;

    @Unique
    private void gctcore$invalidateIndex() {
        this.gctcore$indexDirty = true;
        this.gctcore$orderDirty = true;
    }

    @Unique
    private boolean gctcore$isItemIndexed() {
        int state = this.gctcore$itemIndexedState;
        if (state != 0) {
            return state > 0;
        }
        ItemStackMap.IStackComparator cmp = this.comparator;
        boolean ok = cmp != null && (cmp == ItemStackMap.SIMILAR
                || cmp == ItemStackMap.SIMILAR_WITH_SIZE
                || cmp == ItemStackMap.SIMILAR_WITH_NBT
                || "net.darkhax.itemstages.StageCompare".equals(cmp.getClass().getName()));
        this.gctcore$itemIndexedState = ok ? 1 : -1;
        return ok;
    }

    @Unique
    private IdentityHashMap<Item, List<ItemStack>> gctcore$rebuildIndex() {
        int currentSize = super.size();
        IdentityHashMap<Item, List<ItemStack>> rebuilt = new IdentityHashMap<>(Math.max(16, currentSize));
        for (ItemStack entryKey : super.keySet()) {
            Item item = entryKey == null ? null : entryKey.getItem();
            rebuilt.computeIfAbsent(item, k -> new ArrayList<>(2)).add(entryKey);
        }
        this.gctcore$itemIndex = rebuilt;
        this.gctcore$indexedSize = currentSize;
        this.gctcore$indexDirty = false;
        this.gctcore$orderDirty = false;
        return rebuilt;
    }

    @Unique
    private IdentityHashMap<Item, List<ItemStack>> gctcore$getOrBuildIndex() {
        IdentityHashMap<Item, List<ItemStack>> index = this.gctcore$itemIndex;
        int currentSize = super.size();
        if (!this.gctcore$indexDirty && index != null && this.gctcore$indexedSize == currentSize) {
            return index;
        }
        return gctcore$rebuildIndex();
    }

    @Override
    public Object clone() {
        MixinItemStackMap<?> cloned = (MixinItemStackMap<?>) super.clone();
        // HashMap.clone() 浅复制字段，克隆对象必须独立重建辅助索引。
        cloned.gctcore$itemIndex = null;
        cloned.gctcore$indexedSize = -1;
        cloned.gctcore$invalidateIndex();
        return cloned;
    }

    @Override
    public T put(ItemStack key, T value) {
        if (!this.gctcore$indexDirty && this.gctcore$itemIndex != null) {
            if (this.gctcore$indexedSize != super.size()) {
                this.gctcore$invalidateIndex();
                return super.put(key, value);
            }
            boolean existed = super.containsKey(key);
            T prev = super.put(key, value);
            if (!existed) {
                Item item = key == null ? null : key.getItem();
                this.gctcore$itemIndex.computeIfAbsent(item, k -> new ArrayList<>(2)).add(key);
                this.gctcore$indexedSize = super.size();
                // HashMap iteration order can differ from append order (earlier bucket or resize)
                this.gctcore$orderDirty = true;
            }
            return prev;
        }
        this.gctcore$invalidateIndex();
        return super.put(key, value);
    }

    @Override
    public void putAll(Map<? extends ItemStack, ? extends T> m) {
        this.gctcore$invalidateIndex();
        super.putAll(m);
    }

    @Override
    public void clear() {
        this.gctcore$invalidateIndex();
        this.gctcore$itemIndex = null;
        this.gctcore$indexedSize = 0;
        super.clear();
    }

    @Override
    public T putIfAbsent(ItemStack key, T value) {
        this.gctcore$invalidateIndex();
        return super.putIfAbsent(key, value);
    }

    @Override
    public boolean remove(Object key, Object value) {
        boolean changed = super.remove(key, value);
        if (changed) {
            this.gctcore$invalidateIndex();
        }
        return changed;
    }

    @Override
    public T computeIfAbsent(ItemStack key, Function<? super ItemStack, ? extends T> mappingFunction) {
        this.gctcore$invalidateIndex();
        return super.computeIfAbsent(key, mappingFunction);
    }

    @Override
    public T computeIfPresent(ItemStack key, BiFunction<? super ItemStack, ? super T, ? extends T> remappingFunction) {
        this.gctcore$invalidateIndex();
        return super.computeIfPresent(key, remappingFunction);
    }

    @Override
    public T compute(ItemStack key, BiFunction<? super ItemStack, ? super T, ? extends T> remappingFunction) {
        this.gctcore$invalidateIndex();
        return super.compute(key, remappingFunction);
    }

    @Override
    public T merge(ItemStack key, T value, BiFunction<? super T, ? super T, ? extends T> remappingFunction) {
        this.gctcore$invalidateIndex();
        return super.merge(key, value, remappingFunction);
    }

    @Override
    public Set<ItemStack> keySet() {
        return ItemStackMapViews.wrapSet(super.keySet(), this::gctcore$invalidateIndex);
    }

    @Override
    public Set<Map.Entry<ItemStack, T>> entrySet() {
        return ItemStackMapViews.wrapSet(super.entrySet(), this::gctcore$invalidateIndex);
    }

    @Override
    public Collection<T> values() {
        return ItemStackMapViews.wrapCollection(super.values(), this::gctcore$invalidateIndex);
    }

    @Inject(method = "containsKey", at = @At("HEAD"), cancellable = true, remap = false)
    private void gctcore$fastContainsKey(Object key, CallbackInfoReturnable<Boolean> cir) {
        if (!gctcore$isItemIndexed() || !(key instanceof ItemStack)) {
            return;
        }
        IdentityHashMap<Item, List<ItemStack>> index = gctcore$getOrBuildIndex();
        List<ItemStack> bucket = index.get(((ItemStack) key).getItem());
        if (bucket != null) {
            for (int i = 0, n = bucket.size(); i < n; i++) {
                if (this.comparator.isValid(bucket.get(i), key)) {
                    cir.setReturnValue(Boolean.TRUE);
                    return;
                }
            }
        }
        cir.setReturnValue(super.containsKey(key));
    }

    @Inject(method = "get", at = @At("HEAD"), cancellable = true, remap = false)
    private void gctcore$fastGet(Object key, CallbackInfoReturnable<T> cir) {
        if (!gctcore$isItemIndexed() || !(key instanceof ItemStack)) {
            return;
        }
        IdentityHashMap<Item, List<ItemStack>> index = gctcore$getOrBuildIndex();
        Item item = ((ItemStack) key).getItem();
        List<ItemStack> bucket = index.get(item);
        if (bucket != null) {
            int n = bucket.size();
            if (!this.gctcore$orderDirty || n <= 1) {
                for (int i = 0; i < n; i++) {
                    ItemStack entryKey = bucket.get(i);
                    if (this.comparator.isValid(entryKey, key)) {
                        cir.setReturnValue(super.get(entryKey));
                        return;
                    }
                }
            } else {
                ItemStack firstMatch = null;
                boolean multipleMatches = false;
                for (int i = 0; i < n; i++) {
                    ItemStack entryKey = bucket.get(i);
                    if (this.comparator.isValid(entryKey, key)) {
                        if (firstMatch == null) {
                            firstMatch = entryKey;
                        } else {
                            multipleMatches = true;
                            break;
                        }
                    }
                }
                if (multipleMatches) {
                    // Restore exact HashMap.entrySet() bucket order so first match is 100% identical
                    IdentityHashMap<Item, List<ItemStack>> ordered = gctcore$rebuildIndex();
                    List<ItemStack> orderedBucket = ordered.get(item);
                    if (orderedBucket != null) {
                        for (int i = 0, on = orderedBucket.size(); i < on; i++) {
                            ItemStack entryKey = orderedBucket.get(i);
                            if (this.comparator.isValid(entryKey, key)) {
                                cir.setReturnValue(super.get(entryKey));
                                return;
                            }
                        }
                    }
                } else if (firstMatch != null) {
                    cir.setReturnValue(super.get(firstMatch));
                    return;
                }
            }
        }
        cir.setReturnValue(super.get(key));
    }

    @Inject(method = "remove", at = @At("HEAD"), cancellable = true, remap = false)
    private void gctcore$fastRemove(Object key, CallbackInfoReturnable<T> cir) {
        if (!gctcore$isItemIndexed() || !(key instanceof ItemStack)) {
            return;
        }
        IdentityHashMap<Item, List<ItemStack>> index = gctcore$getOrBuildIndex();
        Item item = ((ItemStack) key).getItem();
        List<ItemStack> bucket = index.get(item);
        if (bucket != null) {
            for (int i = bucket.size() - 1; i >= 0; i--) {
                ItemStack entryKey = bucket.get(i);
                if (this.comparator.isValid(entryKey, key)) {
                    super.remove(entryKey);
                    bucket.remove(i);
                }
            }
            if (bucket.isEmpty()) {
                index.remove(item);
            }
        }
        T removed = super.remove(key);
        if (removed != null) {
            List<ItemStack> remaining = index.get(item);
            if (remaining != null) {
                for (int i = remaining.size() - 1; i >= 0; i--) {
                    if (remaining.get(i) == key) {
                        remaining.remove(i);
                        break;
                    }
                }
                if (remaining.isEmpty()) {
                    index.remove(item);
                }
            }
        }
        this.gctcore$indexedSize = super.size();
        cir.setReturnValue(removed);
    }
}
