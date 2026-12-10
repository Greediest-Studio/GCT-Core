package com.smd.gctcore.common.optimization;

import java.util.AbstractList;
import java.util.List;
import java.util.RandomAccess;

/** 通过版本号记录修改，使配方索引无需在每次查询时遍历列表。 */
public final class VersionedRecipeList<T> extends AbstractList<T> implements RandomAccess {
    private final List<T> delegate;
    private volatile long version;

    public VersionedRecipeList(List<T> delegate) {
        this.delegate = delegate;
    }

    public long getVersion() {
        return version;
    }

    @Override
    public T get(int index) {
        return delegate.get(index);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public T set(int index, T element) {
        T previous = delegate.set(index, element);
        version++;
        return previous;
    }

    @Override
    public void add(int index, T element) {
        delegate.add(index, element);
        modCount++;
        version++;
    }

    @Override
    public T remove(int index) {
        T previous = delegate.remove(index);
        modCount++;
        version++;
        return previous;
    }

    @Override
    protected void removeRange(int fromIndex, int toIndex) {
        delegate.subList(fromIndex, toIndex).clear();
        if (fromIndex != toIndex) {
            modCount++;
            version++;
        }
    }
}
