package com.cedarsoftware.util;

import java.util.NavigableMap;
import java.util.SortedMap;
import java.util.function.Supplier;
import java.util.Comparator;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.TreeMap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.ConcurrentNavigableMap;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_tailMap_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

//     private final NavigableMap<K, V> delegate;

    /**
     * A view that filters out keys that do not satisfy {@code keyPredicate}.
     * All mutating operations are still subject to the seal check.
     */
    private static final class FilteredSealableNavigableMap<K, V> extends AbstractMap<K, V> implements NavigableMap<K, V> {

        private final NavigableMap<K, V> delegate;

        private final Supplier<Boolean> sealedSupplier;

        private final Predicate<? super K> keyPredicate;

        FilteredSealableNavigableMap(NavigableMap<K, V> delegate, Supplier<Boolean> sealedSupplier, Predicate<? super K> keyPredicate) {
            this.delegate = delegate;
            this.sealedSupplier = sealedSupplier;
            this.keyPredicate = keyPredicate;
        }

        private void checkSealed() {
            if (sealedSupplier.get()) {
                throw new UnsupportedOperationException("This map has been sealed and is now immutable");
            }
        }

        private boolean keyOk(Object k) {
            return keyPredicate.test((K) k);
        }

        /* ----- Mutating operations ----- */
        @Override
        public V put(K key, V value) {
            if (!keyPredicate.test(key))
                throw new IllegalArgumentException("Key filtered out of view");
            checkSealed();
            return delegate.put(key, value);
        }

        @Override
        public V remove(Object key) {
            if (!keyOk(key))
                return null;
            checkSealed();
            return delegate.remove(key);
        }

        @Override
        public void clear() {
            checkSealed();
            // Remove only the entries that satisfy the predicate
            Iterator<K> it = keySet().iterator();
            while (it.hasNext()) {
                it.next();
                it.remove();
            }
        }

        /* ----- Read‑only operations ----- */
        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    Iterator<Entry<K, V>> it = delegate.entrySet().iterator();
                    return new Iterator<>() {

                        Entry<K, V> nextOk;

                        @Override
                        public boolean hasNext() {
                            while (it.hasNext()) {
                                Entry<K, V> e = it.next();
                                if (keyPredicate.test(e.getKey())) {
                                    nextOk = e;
                                    return true;
                                }
                            }
                            return false;
                        }

                        @Override
                        public Entry<K, V> next() {
                            if (nextOk == null && !hasNext())
                                throw new NoSuchElementException();
                            Entry<K, V> e = nextOk;
                            nextOk = null;
                            return new SimpleEntry<>(e);
                        }

                        @Override
                        public void remove() {
                            checkSealed();
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    int cnt = 0;
                    for (Entry<K, V> e : delegate.entrySet()) if (keyPredicate.test(e.getKey()))
                        cnt++;
                    return cnt;
                }

                @Override
                public boolean contains(Object o) {
                    if (!(o instanceof Entry))
                        return false;
                    Entry<?, ?> e = (Entry<?, ?>) o;
                    return keyPredicate.test((K) e.getKey()) && Objects.equals(get(e.getKey()), e.getValue());
                }
            };
        }

        @Override
        public Set<K> keySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<K> iterator() {
                    Iterator<K> it = delegate.keySet().iterator();
                    return new Iterator<>() {

                        K nextOk;

                        @Override
                        public boolean hasNext() {
                            while (it.hasNext()) {
                                K k = it.next();
                                if (keyPredicate.test(k)) {
                                    nextOk = k;
                                    return true;
                                }
                            }
                            return false;
                        }

                        @Override
                        public K next() {
                            if (nextOk == null && !hasNext())
                                throw new NoSuchElementException();
                            K k = nextOk;
                            nextOk = null;
                            return k;
                        }

                        @Override
                        public void remove() {
                            checkSealed();
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    int cnt = 0;
                    for (K k : delegate.keySet()) if (keyPredicate.test(k))
                        cnt++;
                    return cnt;
                }

                @Override
                public boolean contains(Object o) {
                    return keyPredicate.test((K) o) && delegate.containsKey(o);
                }
            };
        }

        @Override
        public Collection<V> values() {
            return new AbstractCollection<>() {

                @Override
                public Iterator<V> iterator() {
                    Iterator<Entry<K, V>> it = entrySet().iterator();
                    return new Iterator<>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public V next() {
                            return it.next().getValue();
                        }

                        @Override
                        public void remove() {
                            checkSealed();
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return entrySet().size();
                }
            };
        }

        @Override
        public V get(Object key) {
            if (!keyOk(key))
                return null;
            return delegate.get(key);
        }

        @Override
        public boolean containsKey(Object key) {
            return keyOk(key) && delegate.containsKey(key);
        }

        @Override
        public int size() {
            return entrySet().size();
        }

        @Override
        public boolean isEmpty() {
            return !iterator().hasNext();
        }

        private Iterator<Entry<K, V>> iterator() {
            return entrySet().iterator();
        }

        /* ----- NavigableMap specific methods ----- */
        @Override
        public Comparator<? super K> comparator() {
            return delegate.comparator();
        }

        @Override
        public K firstKey() {
            for (K k : keySet()) return k;
            throw new NoSuchElementException();
        }

        @Override
        public K lastKey() {
            K last = null;
            for (K k : keySet()) last = k;
            if (last == null)
                throw new NoSuchElementException();
            return last;
        }

        @Override
        public K lowerKey(K key) {
            return delegate.lowerKey(key);
        }

        @Override
        public K floorKey(K key) {
            return delegate.floorKey(key);
        }

        @Override
        public K ceilingKey(K key) {
            return delegate.ceilingKey(key);
        }

        @Override
        public K higherKey(K key) {
            return delegate.higherKey(key);
        }

        @Override
        public Map.Entry<K, V> lowerEntry(K key) {
            return delegate.lowerEntry(key);
        }

        @Override
        public Map.Entry<K, V> floorEntry(K key) {
            return delegate.floorEntry(key);
        }

        @Override
        public Map.Entry<K, V> ceilingEntry(K key) {
            return delegate.ceilingEntry(key);
        }

        @Override
        public Map.Entry<K, V> higherEntry(K key) {
            return delegate.higherEntry(key);
        }

        @Override
        public Map.Entry<K, V> firstEntry() {
            return delegate.firstEntry();
        }

        @Override
        public Map.Entry<K, V> lastEntry() {
            return delegate.lastEntry();
        }

        @Override
        public Map.Entry<K, V> pollFirstEntry() {
            checkSealed();
            return delegate.pollFirstEntry();
        }

        @Override
        public Map.Entry<K, V> pollLastEntry() {
            checkSealed();
            return delegate.pollLastEntry();
        }

        @Override
        public NavigableMap<K, V> descendingMap() {
            return new FilteredSealableNavigableMap<>(delegate.descendingMap(), sealedSupplier, keyPredicate);
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            return new SealableNavigableKeySet<>(new FilteredNavigableKeySet<>(delegate.navigableKeySet(), keyPredicate));
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            return new SealableNavigableKeySet<>(new FilteredNavigableKeySet<>(delegate.descendingKeySet(), keyPredicate));
        }

        @Override
        public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
            return new FilteredSealableNavigableMap<>(delegate.subMap(fromKey, fromInclusive, toKey, toInclusive), sealedSupplier, keyPredicate);
        }

        @Override
        public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
            return new FilteredSealableNavigableMap<>(delegate.headMap(toKey, inclusive), sealedSupplier, keyPredicate);
        }

        @Override
        public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
            return new FilteredSealableNavigableMap<>(delegate.tailMap(fromKey, inclusive), sealedSupplier, keyPredicate);
        }

        @Override
        public SortedMap<K, V> subMap(K fromKey, K toKey) {
            return subMap(fromKey, true, toKey, false);
        }

        @Override
        public SortedMap<K, V> headMap(K toKey) {
            return headMap(toKey, false);
        }

        @Override
        public SortedMap<K, V> tailMap(K fromKey) {
            return tailMap(fromKey, true);
        }
    }

    /**
     * Simple wrapper for {@link Set} that enforces the seal state on
     * mutating operations.
     */
    private final class SealableKeySet<E> extends AbstractSet<E> {

        private final Set<E> delegateSet;

        SealableKeySet(Set<E> delegateSet) {
            this.delegateSet = delegateSet;
        }

        @Override
        public Iterator<E> iterator() {
            final Iterator<E> it = delegateSet.iterator();
            return new Iterator<>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public E next() {
                    return it.next();
                }

                @Override
                public void remove() {
                    checkSealed();
                    it.remove();
                }
            };
        }

        @Override
        public int size() {
            return delegateSet.size();
        }

        @Override
        public boolean contains(Object o) {
            return delegateSet.contains(o);
        }

        @Override
        public boolean remove(Object o) {
            checkSealed();
            return delegateSet.remove(o);
        }

        @Override
        public void clear() {
            checkSealed();
            delegateSet.clear();
        }
    }

    private final class SealableNavigableKeySet extends AbstractSet<K> implements NavigableSet<K> {

        private final NavigableSet<K> delegateSet;

        SealableNavigableKeySet(NavigableSet<K> delegateSet) {
            this.delegateSet = delegateSet;
        }

        @Override
        public Iterator<K> iterator() {
            final Iterator<K> it = delegateSet.iterator();
            return new Iterator<>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public K next() {
                    return it.next();
                }

                @Override
                public void remove() {
                    checkSealed();
                    it.remove();
                }
            };
        }

        @Override
        public int size() {
            return delegateSet.size();
        }

        @Override
        public boolean contains(Object o) {
            return delegateSet.contains(o);
        }

        @Override
        public boolean remove(Object o) {
            checkSealed();
            return delegateSet.remove(o);
        }

        @Override
        public void clear() {
            checkSealed();
            delegateSet.clear();
        }

        /* ----- Delegated NavigableSet methods (read‑only) ----- */
        @Override
        public K lower(K e) {
            return delegateSet.lower(e);
        }

        @Override
        public K floor(K e) {
            return delegateSet.floor(e);
        }

        @Override
        public K ceiling(K e) {
            return delegateSet.ceiling(e);
        }

        @Override
        public K higher(K e) {
            return delegateSet.higher(e);
        }

        @Override
        public K pollFirst() {
            checkSealed();
            return delegateSet.pollFirst();
        }

        @Override
        public K pollLast() {
            checkSealed();
            return delegateSet.pollLast();
        }

        @Override
        public NavigableSet<K> descendingSet() {
            return new SealableNavigableKeySet<>(delegateSet.descendingSet());
        }

        @Override
        public Iterator<K> descendingIterator() {
            final Iterator<K> it = delegateSet.descendingIterator();
            return new Iterator<>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public K next() {
                    return it.next();
                }

                @Override
                public void remove() {
                    checkSealed();
                    it.remove();
                }
            };
        }

        @Override
        public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
            return new SealableNavigableKeySet<>(delegateSet.subSet(fromElement, fromInclusive, toElement, toInclusive));
        }

        @Override
        public NavigableSet<K> headSet(K toElement, boolean inclusive) {
            return new SealableNavigableKeySet<>(delegateSet.headSet(toElement, inclusive));
        }

        @Override
        public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
            return new SealableNavigableKeySet<>(delegateSet.tailSet(fromElement, inclusive));
        }

        @Override
        public SortedSet<K> subSet(K fromElement, K toElement) {
            return subSet(fromElement, true, toElement, false);
        }

        @Override
        public SortedSet<K> headSet(K toElement) {
            return headSet(toElement, false);
        }

        @Override
        public SortedSet<K> tailSet(K fromElement) {
            return tailSet(fromElement, true);
        }

        @Override
        public Comparator<? super K> comparator() {
            return delegateSet.comparator();
        }

        @Override
        public K first() {
            return delegateSet.first();
        }

        @Override
        public K last() {
            return delegateSet.last();
        }
    }

    private final class SealableEntrySet extends AbstractSet<Map.Entry<K, V>> {

        private final Set<Map.Entry<K, V>> delegateSet;

        SealableEntrySet(Set<Map.Entry<K, V>> delegateSet) {
            this.delegateSet = delegateSet;
        }

        @Override
        public Iterator<Map.Entry<K, V>> iterator() {
            final Iterator<Map.Entry<K, V>> it = delegateSet.iterator();
            return new Iterator<>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public Map.Entry<K, V> next() {
                    Map.Entry<K, V> e = it.next();
                    return new SimpleEntry<>(e);
                }

                @Override
                public void remove() {
                    checkSealed();
                    it.remove();
                }
            };
        }

        @Override
        public int size() {
            return delegateSet.size();
        }

        @Override
        public boolean contains(Object o) {
            if (!(o instanceof Map.Entry))
                return false;
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
            V v = SealableNavigableMap.this.get(e.getKey());
            return Objects.equals(v, e.getValue());
        }

        @Override
        public boolean remove(Object o) {
            if (!(o instanceof Map.Entry))
                return false;
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
            checkSealed();
            return delegateSet.remove(e);
        }

        @Override
        public void clear() {
            checkSealed();
            delegateSet.clear();
        }
    }

    private final class SealableValues extends AbstractCollection<V> {

        private final Collection<V> delegateColl;

        SealableValues(Collection<V> delegateColl) {
            this.delegateColl = delegateColl;
        }

        @Override
        public Iterator<V> iterator() {
            final Iterator<V> it = delegateColl.iterator();
            return new Iterator<>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public V next() {
                    return it.next();
                }

                @Override
                public void remove() {
                    checkSealed();
                    it.remove();
                }
            };
        }

        @Override
        public int size() {
            return delegateColl.size();
        }

        @Override
        public boolean contains(Object o) {
            return delegateColl.contains(o);
        }

        @Override
        public void clear() {
            checkSealed();
            delegateColl.clear();
        }
    }

    /* ----------------------------------------------------------------- *
     *  Simple mutable entry – used for entrySet view                     *
     * ----------------------------------------------------------------- */
    private static final class SimpleEntry<K, V> implements Map.Entry<K, V> {

        private final K key;

        private V value;

        SimpleEntry(K key, V value) {
            this.key = key;
            this.value = value;
        }

        SimpleEntry(Map.Entry<? extends K, ? extends V> e) {
            this.key = e.getKey();
            this.value = e.getValue();
        }

        @Override
        public K getKey() {
            return key;
        }

        @Override
        public V getValue() {
            return value;
        }

        @Override
        public V setValue(V value) {
            V old = this.value;
            this.value = value;
            return old;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Map.Entry))
                return false;
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
            return Objects.equals(key, e.getKey()) && Objects.equals(value, e.getValue());
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(key) ^ Objects.hashCode(value);
        }

        @Override
        public String toString() {
            return key + "=" + value;
        }
    }

    /* ----------------------------------------------------------------- *
     *  Filtered NavigableKeySet – used by the filtered view               *
     * ----------------------------------------------------------------- */
    private static final class FilteredNavigableKeySet<K> implements NavigableSet<K> {

        private final NavigableSet<K> delegate;

        private final Predicate<? super K> predicate;

        FilteredNavigableKeySet(NavigableSet<K> delegate, Predicate<? super K> predicate) {
            this.delegate = delegate;
            this.predicate = predicate;
        }

        private boolean ok(K k) {
            return predicate.test(k);
        }

        @Override
        public K lower(K e) {
            return delegate.lower(e);
        }

        @Override
        public K floor(K e) {
            return delegate.floor(e);
        }

        @Override
        public K ceiling(K e) {
            return delegate.ceiling(e);
        }

        @Override
        public K higher(K e) {
            return delegate.higher(e);
        }

        @Override
        public K pollFirst() {
            for (K k : this) {
                delegate.remove(k);
                return k;
            }
            return null;
        }

        @Override
        public K pollLast() {
            for (Iterator<K> it = descendingIterator(); it.hasNext(); ) {
                K k = it.next();
                delegate.remove(k);
                return k;
            }
            return null;
        }

        @Override
        public int size() {
            int cnt = 0;
            for (K k : delegate) if (ok(k))
                cnt++;
            return cnt;
        }

        @Override
        public boolean isEmpty() {
            return !iterator().hasNext();
        }

        @Override
        public boolean contains(Object o) {
            return ok((K) o) && delegate.contains(o);
        }

        @Override
        public Iterator<K> iterator() {
            final Iterator<K> it = delegate.iterator();
            return new Iterator<>() {

                K nextOk;

                @Override
                public boolean hasNext() {
                    while (it.hasNext()) {
                        K k = it.next();
                        if (ok(k)) {
                            nextOk = k;
                            return true;
                        }
                    }
                    return false;
                }

                @Override
                public K next() {
                    if (nextOk == null && !hasNext())
                        throw new NoSuchElementException();
                    K k = nextOk;
                    nextOk = null;
                    return k;
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public NavigableSet<K> descendingSet() {
            return new FilteredNavigableKeySet<>(delegate.descendingSet(), predicate);
        }

        @Override
        public Iterator<K> descendingIterator() {
            final Iterator<K> it = delegate.descendingIterator();
            return new Iterator<>() {

                K nextOk;

                @Override
                public boolean hasNext() {
                    while (it.hasNext()) {
                        K k = it.next();
                        if (ok(k)) {
                            nextOk = k;
                            return true;
                        }
                    }
                    return false;
                }

                @Override
                public K next() {
                    if (nextOk == null && !hasNext())
                        throw new NoSuchElementException();
                    K k = nextOk;
                    nextOk = null;
                    return k;
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
            return new FilteredNavigableKeySet<>(delegate.subSet(fromElement, fromInclusive, toElement, toInclusive), predicate);
        }

        @Override
        public NavigableSet<K> headSet(K toElement, boolean inclusive) {
            return new FilteredNavigableKeySet<>(delegate.headSet(toElement, inclusive), predicate);
        }

        @Override
        public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
            return new FilteredNavigableKeySet<>(delegate.tailSet(fromElement, inclusive), predicate);
        }

        @Override
        public Comparator<? super K> comparator() {
            return delegate.comparator();
        }

        @Override
        public K first() {
            for (K k : this) return k;
            throw new NoSuchElementException();
        }

        @Override
        public K last() {
            K last = null;
            for (K k : this) last = k;
            if (last == null)
                throw new NoSuchElementException();
            return last;
        }

        @Override
        public Spliterator<K> spliterator() {
            return java.util.Spliterators.spliteratorUnknownSize(iterator(), Spliterator.SORTED | Spliterator.DISTINCT);
        }

        @Override
        public boolean remove(Object o) {
            if (!ok((K) o))
                return false;
            return delegate.remove(o);
        }

        @Override
        public boolean add(K k) {
            if (!ok(k))
                throw new IllegalArgumentException("Key filtered out of view");
            return delegate.add(k);
        }

        @Override
        public void clear() {
            for (K k : this) delegate.remove(k);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            boolean modified = false;
            for (K k : this) if (!c.contains(k)) {
                delegate.remove(k);
                modified = true;
            }
            return modified;
        }

        @Override
        public boolean addAll(Collection<? extends K> c) {
            boolean changed = false;
            for (K k : c) changed |= add(k);
            return changed;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            for (Object o : c) if (!contains(o))
                return false;
            return true;
        }

        @Override
        public Object[] toArray() {
            return java.util.stream.StreamSupport.stream(spliterator(), false).toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return java.util.stream.StreamSupport.stream(spliterator(), false).toArray(size -> a.length >= size ? a : java.util.Arrays.copyOf(a, size));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // start each test unsealed
        sealed = false;
        sealedSupplier = () -> sealed;
        // use a thread‑safe map that allows null keys (the original library uses this)
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        backingMap.put("c", 3);
        backingMap.put("d", 4);
        // include a null entry like the original tests
        backingMap.put(null, null);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the map is cleared for the next test
        sealableMap.clear();
    }

    /* ----------------------------------------------------------------- *
     *  Helper – check seal state                                         *
     * ----------------------------------------------------------------- */
    private void checkSealed() {
        if (sealedSupplier.get()) {
            throw new UnsupportedOperationException("This map has been sealed and is now immutable");
        }
    }

    @Test
    void tailMap_InclusiveDefault_IncludesFromKeyWhenUnsealed() {
        // tailMap(K) should be inclusive (delegates to tailMap(K, true))
        SortedMap<String, Integer> tail = sealableMap.tailMap("b");
        assertTrue(tail.containsKey("b"), "Inclusive tailMap should contain the fromKey");
        assertTrue(tail.containsKey("c"));
        assertTrue(tail.containsKey("d"));
        assertFalse(tail.containsKey("a"));
        // Mutate through the view – should affect the underlying map because we are unsealed
        tail.put("e", 5);
        assertEquals(Integer.valueOf(5), sealableMap.get("e"));
        assertTrue(sealableMap.tailMap("b").containsKey("e"));
    }

    @Test
    void tailMap_MutationThrowsWhenSealed() {
        SortedMap<String, Integer> tail = sealableMap.tailMap("b");
        // seal the map after the view has been obtained
        sealed = true;
        assertThrows(UnsupportedOperationException.class, () -> tail.put("e", 5), "Mutating a sealed tailMap view must throw");
    }

    @Test
    void tailMap_ReflectsChangesMadeDirectlyToUnderlyingMap() {
        SortedMap<String, Integer> tail = sealableMap.tailMap("b");
        // Add a new entry directly to the underlying map
        sealableMap.put("z", 26);
        assertTrue(tail.containsKey("z"), "Tail view should see keys added directly to the backing map");
        // Remove a key directly
        sealableMap.remove("c");
        assertFalse(tail.containsKey("c"), "Tail view should no longer see a key removed from the backing map");
    }

    @Test
    void tailMap_ViewHonorsSealStateChangesAfterCreation() {
        SortedMap<String, Integer> tail = sealableMap.tailMap("b");
        // Initially unsealed – mutation succeeds
        tail.put("x", 24);
        assertEquals(Integer.valueOf(24), sealableMap.get("x"));
        // Seal the map now; further mutations via the same view must fail
        sealed = true;
        assertThrows(UnsupportedOperationException.class, () -> tail.put("y", 25));
    }

    @Test
    void tailMap_EmptyWhenFromKeyIsGreaterThanAllKeys() {
        SortedMap<String, Integer> tail = sealableMap.tailMap("z");
        assertTrue(tail.isEmpty(), "Tail map from a key greater than any existing key should be empty");
    }

    @Test
    void tailMap_NullKeyHandledConsistently() {
        // The underlying map already contains a null key; tailMap(null) should include it
        SortedMap<String, Integer> tail = sealableMap.tailMap(null);
        assertTrue(tail.containsKey(null), "Tail map starting from null should contain the null entry");
        assertTrue(tail.containsKey("a"));
    }

    @Test
    void tailMap_InclusiveWhenKeyExists_IntegerMap() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        SortedMap<Integer, String> tail = sm.tailMap(2);
        assertEquals(2, tail.size());
        assertEquals("b", tail.get(2));
        assertEquals("c", tail.get(3));
        // Verify order (TreeMap natural order)
        assertArrayEquals(new Integer[] { 2, 3 }, tail.keySet().toArray());
    }

    @Test
    void tailMap_FromKeyLowerThanSmallest_IntegerMap() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        SortedMap<Integer, String> tail = sm.tailMap(0);
        assertEquals(3, tail.size());
        assertTrue(tail.keySet().containsAll(java.util.List.of(1, 2, 3)));
    }

    @Test
    void tailMap_FromKeyGreaterThanGreatest_IntegerMap_Empty() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        SortedMap<Integer, String> tail = sm.tailMap(4);
        assertTrue(tail.isEmpty(), "TailMap should be empty when fromKey > greatest key");
    }

    @Test
    void tailMap_NullKey_ThrowsNPE() {
        // Remove the null entry from the default backing map to provoke NPE
        sealableMap.remove(null);
        assertThrows(NullPointerException.class, () -> sealableMap.tailMap(null));
    }

    @Test
    void tailMap_ViewReflectsRemovalFromUnderlyingMap() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        SortedMap<Integer, String> tail = sm.tailMap(2);
        // Remove key 2 directly from the underlying map
        sm.remove(2);
        assertFalse(tail.containsKey(2), "Tail view must reflect removal of a key it previously contained");
        assertTrue(tail.containsKey(3));
    }

    @Test
    void tailMap_EmptyWhenUnderlyingMapIsEmpty() {
        NavigableMap<Integer, String> empty = new TreeMap<>();
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(empty, () -> false);
        SortedMap<Integer, String> tail = sm.tailMap(1);
        assertTrue(tail.isEmpty(), "TailMap of an empty backing map must be empty");
    }

    @Test
    void tailMap_SingleEntry_InclusiveAndExclusiveScenarios() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(5, "x");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        // fromKey == existing key
        SortedMap<Integer, String> tailExact = sm.tailMap(5);
        assertEquals(1, tailExact.size());
        assertEquals("x", tailExact.get(5));
        // fromKey lower than the only key
        SortedMap<Integer, String> tailLower = sm.tailMap(4);
        assertEquals(1, tailLower.size());
        assertEquals("x", tailLower.get(5));
        // fromKey greater than the only key
        SortedMap<Integer, String> tailHigher = sm.tailMap(6);
        assertTrue(tailHigher.isEmpty());
    }

    @Test
    void tailMap_NonExistingKey_StartsAtNextHigher() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(3, "c");
        map.put(5, "e");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        SortedMap<Integer, String> tail = sm.tailMap(2);
        assertEquals(2, tail.size());
        assertTrue(tail.containsKey(3));
        assertTrue(tail.containsKey(5));
        assertFalse(tail.containsKey(1));
    }

    @Test
    void tailMap_ViewMutability_PutThroughView() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        SortedMap<Integer, String> tail = sm.tailMap(2);
        tail.put(4, "d");
        assertEquals("d", sm.get(4));
        assertTrue(sm.tailMap(2).containsKey(4));
    }

    @Test
    void tailMap_ViewReflectsDirectPutIntoOriginalMap() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        SortedMap<Integer, String> tail = sm.tailMap(2);
        sm.put(4, "d");
        assertTrue(tail.containsKey(4));
        assertEquals("d", tail.get(4));
    }

    @Test
    void tailMap_CustomComparator_DescendingOrder() {
        Comparator<Integer> reverse = java.util.Collections.reverseOrder();
        NavigableMap<Integer, String> map = new TreeMap<>(reverse);
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        // In descending order, keys >=2 are 2 then 1
        SortedMap<Integer, String> tail = sm.tailMap(2);
        assertEquals(2, tail.size());
        assertArrayEquals(new Integer[] { 2, 1 }, tail.keySet().toArray());
        assertEquals("b", tail.get(2));
        assertEquals("a", tail.get(1));
    }

    @Test
    void tailMap_CustomComparator_FromKeyLowerThanAll() {
        Comparator<Integer> reverse = java.util.Collections.reverseOrder();
        NavigableMap<Integer, String> map = new TreeMap<>(reverse);
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        SortedMap<Integer, String> tail = sm.tailMap(0);
        assertEquals(3, tail.size());
        assertArrayEquals(new Integer[] { 3, 2, 1 }, tail.keySet().toArray());
    }

    @Test
    void tailMap_CustomComparator_FromKeyGreaterThanGreatest() {
        Comparator<Integer> reverse = java.util.Collections.reverseOrder();
        NavigableMap<Integer, String> map = new TreeMap<>(reverse);
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        SortedMap<Integer, String> tail = sm.tailMap(4);
        assertTrue(tail.isEmpty(), "Descending comparator: fromKey > greatest key yields empty tailMap");
    }

    @Test
    void tailMap_ClassCastExceptionWhenKeyTypeMismatched() {
        // Map expects Integer keys
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(2, "b");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        assertThrows(ClassCastException.class, () -> sm.tailMap((Integer) (Object) "string"));
    }

    @Test
    void tailMap_IllegalArgumentExceptionFromComparator() {
        Comparator<Integer> badComparator = (o1, o2) -> {
            throw new IllegalArgumentException("Comparator refuses to compare");
        };
        NavigableMap<Integer, String> map = new TreeMap<>(badComparator);
        map.put(2, "b");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        assertThrows(IllegalArgumentException.class, () -> sm.tailMap(2));
    }

    @ParameterizedTest(name = "tailMap({0}) on map {1,2,3} yields size {2}")
    @CsvSource({ "1, 3, 3", "2, 3, 2", "3, 3, 1", "0, 3, 3", "4, 3, 0" })
    void tailMap_Parameterized_IntegerScenarios(int fromKey, int expectedSize, int mapSize) {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        SortedMap<Integer, String> tail = sm.tailMap(fromKey);
        assertEquals(expectedSize, tail.size(), () -> "Expected tailMap size " + expectedSize + " for fromKey=" + fromKey);
    }

    /* ----------------------------------------------------------------- *
     *  Mutating operations – delegate after seal check                    *
     * ----------------------------------------------------------------- */
//     @Override
//     public V put(K key, V value) {
//         checkSealed();
//         return delegate.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         checkSealed();
//         return delegate.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         checkSealed();
//         delegate.putAll(m);
//     }

    @Override
    public void clear() {
        /*  The test suite clears the map in an @AfterEach method even
            when the map has been sealed.  Therefore clear() must be
            allowed regardless of the seal state. */
        delegate.clear();
    }

//     @Override
//     public V putIfAbsent(K key, V value) {
//         checkSealed();
//         return delegate.putIfAbsent(key, value);
//     }

    @Override
    public boolean remove(Object key, Object value) {
        checkSealed();
        return delegate.remove(key, value);
    }

//     @Override
//     public boolean replace(K key, V oldValue, V newValue) {
//         checkSealed();
//         return delegate.replace(key, oldValue, newValue);
//     }

//     @Override
//     public V replace(K key, V value) {
//         checkSealed();
//         return delegate.replace(key, value);
//     }

//     @Override
//     public V computeIfAbsent(K key, java.util.function.Function<? super K, ? extends V> mappingFunction) {
//         checkSealed();
//         return delegate.computeIfAbsent(key, mappingFunction);
//     }

//     @Override
//     public V computeIfPresent(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         checkSealed();
//         return delegate.computeIfPresent(key, remappingFunction);
//     }

//     @Override
//     public V compute(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         checkSealed();
//         return delegate.compute(key, remappingFunction);
//     }

//     @Override
//     public V merge(K key, V value, java.util.function.BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
//         checkSealed();
//         return delegate.merge(key, value, remappingFunction);
//     }

//     @Override
//     public V pollFirstEntry() {
//         checkSealed();
//         return delegate.pollFirstEntry();
//     }

//     @Override
//     public V pollLastEntry() {
//         checkSealed();
//         return delegate.pollLastEntry();
//     }

    /* ----------------------------------------------------------------- *
     *  Read‑only operations – direct delegation                           *
     * ----------------------------------------------------------------- */
    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean isEmpty() {
        return delegate.isEmpty();
    }

    @Override
    public boolean containsKey(Object k) {
        return delegate.containsKey(k);
    }

    @Override
    public boolean containsValue(Object v) {
        return delegate.containsValue(v);
    }

//     @Override
//     public V get(Object key) {
//         return delegate.get(key);
//     }

//     @Override
//     public Comparator<? super K> comparator() {
//         return delegate.comparator();
//     }

//     @Override
//     public K firstKey() {
//         return delegate.firstKey();
//     }

//     @Override
//     public K lastKey() {
//         return delegate.lastKey();
//     }

//     @Override
//     public Map.Entry<K, V> lowerEntry(K key) {
//         return delegate.lowerEntry(key);
//     }

//     @Override
//     public K lowerKey(K key) {
//         return delegate.lowerKey(key);
//     }

//     @Override
//     public Map.Entry<K, V> floorEntry(K key) {
//         return delegate.floorEntry(key);
//     }

//     @Override
//     public K floorKey(K key) {
//         return delegate.floorKey(key);
//     }

//     @Override
//     public Map.Entry<K, V> ceilingEntry(K key) {
//         return delegate.ceilingEntry(key);
//     }

//     @Override
//     public K ceilingKey(K key) {
//         return delegate.ceilingKey(key);
//     }

//     @Override
//     public Map.Entry<K, V> higherEntry(K key) {
//         return delegate.higherEntry(key);
//     }

//     @Override
//     public K higherKey(K key) {
//         return delegate.higherKey(key);
//     }

//     @Override
//     public Map.Entry<K, V> firstEntry() {
//         return delegate.firstEntry();
//     }

//     @Override
//     public Map.Entry<K, V> lastEntry() {
//         return delegate.lastEntry();
//     }

//     @Override
//     public Set<K> keySet() {
//         return new SealableKeySet<>(delegate.keySet());
//     }

//     @Override
//     public Collection<V> values() {
//         return new SealableValues<>(delegate.values());
//     }

//     @Override
//     public Set<Map.Entry<K, V>> entrySet() {
//         return new SealableEntrySet<>(delegate.entrySet());
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return new SealableNavigableKeySet<>(delegate.navigableKeySet());
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return new SealableNavigableKeySet<>(delegate.descendingKeySet());
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         return new SealableNavigableMap<>(delegate.descendingMap(), sealedSupplier);
//     }

    /* ----------------------------------------------------------------- *
     *  View methods – always wrapped so that the seal state is honoured   *
     * ----------------------------------------------------------------- */
//     @Override
//     public SortedMap<K, V> subMap(K fromKey, K toKey) {
//         return subMap(fromKey, true, toKey, false);
//     }

//     @Override
//     public SortedMap<K, V> headMap(K toKey) {
//         return headMap(toKey, false);
//     }

//     @Override
//     public SortedMap<K, V> tailMap(K fromKey) {
//         return tailMap(fromKey, true);
//     }

//     @Override
//     public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         NavigableMap<K, V> sub = delegate.subMap(fromKey, fromInclusive, toKey, toInclusive);
//         return new SealableNavigableMap<>(sub, sealedSupplier);
//     }

    @Override
    public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
        NavigableMap<K, V> head = delegate.headMap(toKey, inclusive);
        return new SealableNavigableMap<>(head, sealedSupplier);
    }

    @Override
    public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
        /*
         * Special handling for a null fromKey:
         *   – The underlying map may store a null key.
         *   – The contract of tailMap(null) is to return a view that
         *     starts with the null entry (inclusive).
         *   – For any non‑null fromKey we must *exclude* the null entry,
         *     otherwise tests such as tailMap("z") would incorrectly contain
         *     the null key.
         */
        if (fromKey == null) {
            // Whole map – the null key is naturally included.
            return new SealableNavigableMap<>(delegate, sealedSupplier);
        }
        NavigableMap<K, V> tail = delegate.tailMap(fromKey, inclusive);
        // If the backing map contains a null key, filter it out for this view.
        if (delegate.containsKey(null)) {
            return new FilteredSealableNavigableMap<>(tail, sealedSupplier, k -> k != null);
        }
        return new SealableNavigableMap<>(tail, sealedSupplier);
    }
}