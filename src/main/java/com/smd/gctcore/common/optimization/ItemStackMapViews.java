package com.smd.gctcore.common.optimization;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;
import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Lightweight delegating view wrappers that invoke an invalidation callback on any
 * structural mutation via {@code keySet()}, {@code entrySet()}, {@code values()},
 * or their iterators. Lives outside the mixin package so it can be loaded normally.
 */
public final class ItemStackMapViews {

    private ItemStackMapViews() {
    }

    public static <E> Set<E> wrapSet(Set<E> delegate, Runnable onMutate) {
        return new InvalidatingSet<>(delegate, onMutate);
    }

    public static <E> Collection<E> wrapCollection(Collection<E> delegate, Runnable onMutate) {
        return new InvalidatingCollection<>(delegate, onMutate);
    }

    private static final class InvalidatingIterator<E> implements Iterator<E> {
        private final Iterator<E> delegate;
        private final Runnable onMutate;

        InvalidatingIterator(Iterator<E> delegate, Runnable onMutate) {
            this.delegate = delegate;
            this.onMutate = onMutate;
        }

        @Override
        public boolean hasNext() {
            return this.delegate.hasNext();
        }

        @Override
        public E next() {
            return this.delegate.next();
        }

        @Override
        public void remove() {
            this.delegate.remove();
            this.onMutate.run();
        }

        @Override
        public void forEachRemaining(Consumer<? super E> action) {
            this.delegate.forEachRemaining(action);
        }
    }

    private static class InvalidatingCollection<E> implements Collection<E> {
        protected final Collection<E> delegate;
        protected final Runnable onMutate;

        InvalidatingCollection(Collection<E> delegate, Runnable onMutate) {
            this.delegate = delegate;
            this.onMutate = onMutate;
        }

        @Override
        public int size() {
            return this.delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return this.delegate.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return this.delegate.contains(o);
        }

        @Override
        public Iterator<E> iterator() {
            return new InvalidatingIterator<>(this.delegate.iterator(), this.onMutate);
        }

        @Override
        public Object[] toArray() {
            return this.delegate.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return this.delegate.toArray(a);
        }

        @Override
        public boolean add(E e) {
            boolean changed = this.delegate.add(e);
            if (changed) {
                this.onMutate.run();
            }
            return changed;
        }

        @Override
        public boolean remove(Object o) {
            boolean changed = this.delegate.remove(o);
            if (changed) {
                this.onMutate.run();
            }
            return changed;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return this.delegate.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            boolean changed = this.delegate.addAll(c);
            if (changed) {
                this.onMutate.run();
            }
            return changed;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            boolean changed = this.delegate.removeAll(c);
            if (changed) {
                this.onMutate.run();
            }
            return changed;
        }

        @Override
        public boolean removeIf(Predicate<? super E> filter) {
            boolean changed = this.delegate.removeIf(filter);
            if (changed) {
                this.onMutate.run();
            }
            return changed;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            boolean changed = this.delegate.retainAll(c);
            if (changed) {
                this.onMutate.run();
            }
            return changed;
        }

        @Override
        public void clear() {
            if (!this.delegate.isEmpty()) {
                this.delegate.clear();
                this.onMutate.run();
            } else {
                this.delegate.clear();
            }
        }

        @Override
        public Spliterator<E> spliterator() {
            return this.delegate.spliterator();
        }

        @Override
        public boolean equals(Object o) {
            return o == this || this.delegate.equals(o);
        }

        @Override
        public int hashCode() {
            return this.delegate.hashCode();
        }

        @Override
        public String toString() {
            return this.delegate.toString();
        }
    }

    private static final class InvalidatingSet<E> extends InvalidatingCollection<E> implements Set<E> {
        InvalidatingSet(Set<E> delegate, Runnable onMutate) {
            super(delegate, onMutate);
        }
    }
}
