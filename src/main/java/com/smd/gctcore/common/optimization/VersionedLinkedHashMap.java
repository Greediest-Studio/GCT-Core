package com.smd.gctcore.common.optimization;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * {@link LinkedHashMap} subclass exposing an O(1) modification version counter incremented
 * on every direct and view-based mutation so cached indexes never need to scan keys to validate.
 */
public final class VersionedLinkedHashMap<K, V> extends LinkedHashMap<K, V> {

    private int version;

    public VersionedLinkedHashMap() {
        super();
    }

    public VersionedLinkedHashMap(Map<? extends K, ? extends V> initial) {
        super(initial);
    }

    public int getVersion() {
        return this.version;
    }

    private void bumpVersion() {
        this.version++;
    }

    @Override
    public V put(K key, V value) {
        this.version++;
        return super.put(key, value);
    }

    @Override
    public void putAll(Map<? extends K, ? extends V> m) {
        this.version++;
        super.putAll(m);
    }

    @Override
    public V remove(Object key) {
        this.version++;
        return super.remove(key);
    }

    @Override
    public boolean remove(Object key, Object value) {
        boolean removed = super.remove(key, value);
        if (removed) {
            this.version++;
        }
        return removed;
    }

    @Override
    public void clear() {
        this.version++;
        super.clear();
    }

    @Override
    public V putIfAbsent(K key, V value) {
        this.version++;
        return super.putIfAbsent(key, value);
    }

    @Override
    public boolean replace(K key, V oldValue, V newValue) {
        boolean replaced = super.replace(key, oldValue, newValue);
        if (replaced) {
            this.version++;
        }
        return replaced;
    }

    @Override
    public V replace(K key, V value) {
        this.version++;
        return super.replace(key, value);
    }

    @Override
    public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
        this.version++;
        super.replaceAll(function);
    }

    @Override
    public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
        this.version++;
        return super.computeIfAbsent(key, mappingFunction);
    }

    @Override
    public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        this.version++;
        return super.computeIfPresent(key, remappingFunction);
    }

    @Override
    public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        this.version++;
        return super.compute(key, remappingFunction);
    }

    @Override
    public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        this.version++;
        return super.merge(key, value, remappingFunction);
    }

    @Override
    public Set<K> keySet() {
        return ItemStackMapViews.wrapSet(super.keySet(), this::bumpVersion);
    }

    @Override
    public Set<Map.Entry<K, V>> entrySet() {
        return ItemStackMapViews.wrapSet(super.entrySet(), this::bumpVersion);
    }

    @Override
    public Collection<V> values() {
        return ItemStackMapViews.wrapCollection(super.values(), this::bumpVersion);
    }
}
