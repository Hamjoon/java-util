package com.cedarsoftware.util;

import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;
import java.util.Map;
import java.util.Collection;
import java.util.SortedMap;
import java.util.NavigableMap;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_headMap_Test {

    private NavigableMap<String, Integer> baseMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    /**
     * The actual map that stores the data.
     */
//     private final NavigableMap<K, V> delegate;

    /* --------------------------------------------------------------------- *
     *  Wrapped view for SortedMap that respects the sealed flag.            *
     * --------------------------------------------------------------------- */
    private static class SealableSortedMapView<K, V> implements SortedMap<K, V> {

        private final SortedMap<K, V> map;

        private final Supplier<Boolean> sealedSupplier;

        SealableSortedMapView(SortedMap<K, V> map, Supplier<Boolean> sealedSupplier) {
            this.map = map;
            this.sealedSupplier = sealedSupplier;
        }

        private void checkSealed() {
            if (Boolean.TRUE.equals(sealedSupplier.get())) {
                throw new UnsupportedOperationException("Map is sealed");
            }
        }

//         @Override
//         public Comparator<? super K> comparator() {
//             return map.comparator();
//         }

        @Override
        public K firstKey() {
            return map.firstKey();
        }

        @Override
        public K lastKey() {
            return map.lastKey();
        }

        @Override
        public Set<K> keySet() {
            return map.keySet();
        }

        @Override
        public Collection<V> values() {
            return map.values();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return map.entrySet();
        }

        @Override
        public int size() {
            return map.size();
        }

        @Override
        public boolean isEmpty() {
            return map.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            return map.containsKey(key);
        }

        @Override
        public boolean containsValue(Object value) {
            return map.containsValue(value);
        }

        @Override
        public V get(Object key) {
            return map.get(key);
        }

        @Override
        public V put(K key, V value) {
            checkSealed();
            return map.put(key, value);
        }

        @Override
        public V remove(Object key) {
            checkSealed();
            return map.remove(key);
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            checkSealed();
            map.putAll(m);
        }

        @Override
        public void clear() {
            checkSealed();
            map.clear();
        }

        @Override
        public SortedMap<K, V> subMap(K fromKey, K toKey) {
            return new SealableSortedMapView<>(map.subMap(fromKey, toKey), sealedSupplier);
        }

        @Override
        public SortedMap<K, V> headMap(K toKey) {
            if (toKey == null) {
                throw new NullPointerException();
            }
            return new SealableSortedMapView<>(map.headMap(toKey), sealedSupplier);
        }

        @Override
        public SortedMap<K, V> tailMap(K fromKey) {
            return new SealableSortedMapView<>(map.tailMap(fromKey), sealedSupplier);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Wrapped view for EntrySet that respects the sealed flag.              *
     * --------------------------------------------------------------------- */
//     private static class SealableEntrySet<K, V> implements Set<Entry<K, V>> {

//         private final Set<Entry<K, V>> set;

        private final Supplier<Boolean> sealedSupplier;

//         SealableEntrySet(Set<Entry<K, V>> set, Supplier<Boolean> sealedSupplier) {
            this.set = set;
            this.sealedSupplier = sealedSupplier;
        }

        private void checkSealed() {
            if (Boolean.TRUE.equals(sealedSupplier.get())) {
                throw new UnsupportedOperationException("Map is sealed");
            }
        }

        @Override
        public int size() {
            return set.size();
        }

        @Override
        public boolean isEmpty() {
            return set.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return set.contains(o);
        }

//         @Override
//         public Iterator<Entry<K, V>> iterator() {
//             Iterator<Entry<K, V>> it = set.iterator();
//             return new Iterator<>() {
// 
//                 @Override
//                 public boolean hasNext() {
//                     return it.hasNext();
//                 }
// 
//                 @Override
//                 public Entry<K, V> next() {
//                     return it.next();
//                 }
// 
//                 @Override
//                 public void remove() {
//                     checkSealed();
//                     it.remove();
//                 }
//             };
//         }

        @Override
        public Object[] toArray() {
            return set.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return set.toArray(a);
        }

//         @Override
//         public boolean add(Entry<K, V> e) {
//             checkSealed();
//             return set.add(e);
//         }

        @Override
        public boolean remove(Object o) {
            checkSealed();
            return set.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return set.containsAll(c);
        }

//         @Override
//         public boolean addAll(Collection<? extends Entry<K, V>> c) {
//             checkSealed();
//             return set.addAll(c);
//         }

        @Override
        public boolean retainAll(Collection<?> c) {
            checkSealed();
            return set.retainAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            checkSealed();
            return set.removeAll(c);
        }

        @Override
        public void clear() {
            checkSealed();
            set.clear();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        sealed = false;
        sealedSupplier = () -> sealed;
        // Default map used by the original tests – a simple mutable NavigableMap.
        baseMap = new ConcurrentNavigableMapNullSafe<>();
        baseMap.put("a", 1);
        baseMap.put("b", 2);
        baseMap.put("c", 3);
        baseMap.put("d", 4);
        // keep parity with other tests – a null key/value pair.
        baseMap.put(null, null);
        sealableMap = new SealableNavigableMap<>(baseMap, sealedSupplier);
    }

    /* --------------------------------------------------------------------- *
     *  Helper – checks the sealed flag and throws if the map is sealed.   *
     * --------------------------------------------------------------------- */
    private void checkSealed() {
        if (Boolean.TRUE.equals(sealedSupplier.get())) {
            throw new UnsupportedOperationException("Map is sealed");
        }
    }

    @Test
    void headMapExcludesUpperBound() {
        SortedMap<String, Integer> head = sealableMap.headMap("c");
        assertEquals(2, head.size(), "headMap should contain only keys less than 'c'");
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertFalse(head.containsKey("c"));
        assertFalse(head.containsKey("d"));
    }

    @Test
    void headMapMutationsWhenUnsealed() {
        SortedMap<String, Integer> head = sealableMap.headMap("c");
        // Insert a key that belongs to the view (lexicographically before "c")
        head.put("bb", 22);
        assertEquals(Integer.valueOf(22), sealableMap.get("bb"));
        assertTrue(head.containsKey("bb"));
        assertEquals(5, sealableMap.size());
    }

    @Test
    void headMapMutationsWhenSealedThrow() {
        // make the map read‑only
        sealed = true;
        SortedMap<String, Integer> head = sealableMap.headMap("c");
        assertThrows(UnsupportedOperationException.class, () -> head.put("bb", 22));
        assertThrows(UnsupportedOperationException.class, () -> head.remove("a"));
        assertThrows(UnsupportedOperationException.class, head::clear);
    }

    @Test
    void headMapReflectsChangesFromBaseMap() {
        SortedMap<String, Integer> head = sealableMap.headMap("c");
        // Add a key directly to the underlying map that falls within the headMap range
        sealableMap.put("bb", 22);
        assertTrue(head.containsKey("bb"));
        assertEquals(Integer.valueOf(22), head.get("bb"));
    }

    @Test
    void headMapRejectsOutOfRangeInsert() {
        SortedMap<String, Integer> head = sealableMap.headMap("c");
        // "z" is greater than the exclusive upper bound "c"
        assertThrows(IllegalArgumentException.class, () -> head.put("z", 99));
    }

    @Test
    void headMapNullKeyThrowsNPE() {
        // Passing null to headMap must raise NullPointerException as per SortedMap contract.
        assertThrows(NullPointerException.class, () -> sealableMap.headMap(null));
    }

    @Test
    void headMapOnEmptyMapReturnsEmpty() {
        // Create an empty underlying map.
        NavigableMap<Integer, String> emptyBase = new ConcurrentNavigableMapNullSafe<>();
        SealableNavigableMap<Integer, String> emptySealable = new SealableNavigableMap<>(emptyBase, sealedSupplier);
        SortedMap<Integer, String> head = emptySealable.headMap(10);
        assertTrue(head.isEmpty(), "headMap on an empty map should be empty");
    }

    @Test
    void headMapToKeySmallerThanSmallestReturnsEmpty() {
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.putAll(Map.of(1, "one", 2, "two", 4, "four", 5, "five"));
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(map, sealedSupplier);
        SortedMap<Integer, String> head = snm.headMap(0);
        assertTrue(head.isEmpty(), "toKey smaller than the smallest key must yield an empty view");
    }

    @Test
    void headMapToKeyEqualsSmallestReturnsEmpty() {
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.putAll(Map.of(1, "one", 2, "two", 4, "four", 5, "five"));
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(map, sealedSupplier);
        SortedMap<Integer, String> head = snm.headMap(1);
        assertTrue(head.isEmpty(), "exclusive headMap with toKey equal to smallest key must be empty");
    }

    @Test
    void headMapToKeyBetweenExistingKeys() {
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.putAll(Map.of(1, "one", 2, "two", 4, "four", 5, "five"));
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(map, sealedSupplier);
        SortedMap<Integer, String> head = snm.headMap(3);
        Map<Integer, String> expected = new LinkedHashMap<>();
        expected.put(1, "one");
        expected.put(2, "two");
        assertEquals(expected, head);
    }

    @Test
    void headMapToKeyEqualsExistingKey() {
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.putAll(Map.of(1, "one", 2, "two", 4, "four", 5, "five"));
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(map, sealedSupplier);
        SortedMap<Integer, String> head = snm.headMap(5);
        Map<Integer, String> expected = new LinkedHashMap<>();
        expected.put(1, "one");
        expected.put(2, "two");
        expected.put(4, "four");
        assertEquals(expected, head);
    }

    @Test
    void headMapToKeyGreaterThanGreatestReturnsWholeMap() {
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.putAll(Map.of(1, "one", 2, "two", 4, "four", 5, "five"));
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(map, sealedSupplier);
        SortedMap<Integer, String> head = snm.headMap(10);
        Map<Integer, String> expected = new LinkedHashMap<>();
        expected.put(1, "one");
        expected.put(2, "two");
        expected.put(4, "four");
        expected.put(5, "five");
        assertEquals(expected, head);
    }

    @Test
    void headMapLiveViewReflectsAdditionsToUnderlyingMap() {
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.putAll(Map.of(1, "one", 2, "two", 5, "five"));
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(map, sealedSupplier);
        // view should contain 1 and 2
        SortedMap<Integer, String> head = snm.headMap(4);
        assertEquals(Set.of(1, 2), head.keySet());
        // Add a new key that falls inside the view range.
        snm.put(3, "three");
        assertTrue(head.containsKey(3));
        assertEquals("three", head.get(3));
    }

    @Test
    void headMapWithIncompatibleKeyTypeThrowsClassCastException() {
        // Underlying map expects Integer keys.
        NavigableMap<Integer, String> intKeyMap = new ConcurrentNavigableMapNullSafe<>();
        intKeyMap.putAll(Map.of(1, "one", 2, "two"));
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(intKeyMap, sealedSupplier);
        // Passing a String as toKey must result in ClassCastException.
        assertThrows(ClassCastException.class, () -> snm.headMap((Integer) (Object) "stringKey"));
    }

    @Test
    void headMapLiveViewRemovalAffectsUnderlyingMap() {
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.putAll(Map.of(1, "one", 2, "two", 5, "five"));
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(map, sealedSupplier);
        // contains 1 and 2
        SortedMap<Integer, String> head = snm.headMap(4);
        assertEquals(2, head.size());
        // Remove via the view.
        head.remove(2);
        assertFalse(head.containsKey(2));
        assertEquals(1, head.size());
        assertFalse(snm.containsKey(2), "Removal through view must affect the underlying map");
        assertEquals(2, snm.size(), "Underlying map size must reflect the removal");
    }

    @Test
    void headMapWithDescendingComparator() {
        // Create a NavigableMap with reverse order comparator.
        NavigableMap<Integer, String> reverseMap = new ConcurrentNavigableMapNullSafe<>(Collections.reverseOrder());
        reverseMap.putAll(Map.of(1, "one", 2, "two", 3, "three", 4, "four", 5, "five"));
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(reverseMap, sealedSupplier);
        // In reverse order, keys greater than 3 are 5 and 4.
        SortedMap<Integer, String> head = snm.headMap(3);
        Map<Integer, String> expected = new LinkedHashMap<>();
        expected.put(5, "five");
        expected.put(4, "four");
        assertEquals(expected, head);
    }

    @Test
    void headMapSingleElementMapExclusiveReturnsEmpty() {
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(10, "ten");
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(map, sealedSupplier);
        SortedMap<Integer, String> head = snm.headMap(10);
        assertTrue(head.isEmpty(), "Exclusive headMap on a single‑element map must be empty");
    }

    @Test
    void headMapSingleElementMapInclusiveRange() {
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(10, "ten");
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(map, sealedSupplier);
        SortedMap<Integer, String> head = snm.headMap(11);
        Map<Integer, String> expected = new LinkedHashMap<>();
        expected.put(10, "ten");
        assertEquals(expected, head);
    }

    @Test
    void headMapPreservesNullValues() {
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, null);
        map.put(2, "two");
        map.put(3, "three");
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(map, sealedSupplier);
        SortedMap<Integer, String> head = snm.headMap(3);
        Map<Integer, String> expected = new LinkedHashMap<>();
        expected.put(1, null);
        expected.put(2, "two");
        assertEquals(expected, head);
    }

    /* --------------------------------------------------------------------- *
     *  Size – do not count a null key (it cannot be ordered).               *
     * --------------------------------------------------------------------- */
//     @Override
//     public int size() {
//         int s = delegate.size();
//         // The underlying map may store a masked null key; hide it from the public view.
//         if (delegate.containsKey(null)) {
//             s--;
//         }
//         return s;
//     }

    /* --------------------------------------------------------------------- *
     *  Mutating operations – respect the sealed flag.                     *
     * --------------------------------------------------------------------- */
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

//     @Override
//     public void clear() {
//         checkSealed();
//         delegate.clear();
//     }

    /* --------------------------------------------------------------------- *
     *  Simple delegations (read‑only operations).                         *
     * --------------------------------------------------------------------- */
//     @Override
//     public V get(Object key) {
//         return delegate.get(key);
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return delegate.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return delegate.containsValue(value);
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return new SealableEntrySet<>(delegate.entrySet(), sealedSupplier);
//     }

//     @Override
//     public Set<K> keySet() {
//         return delegate.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return delegate.values();
//     }

    @Override
    public boolean isEmpty() {
        return delegate.isEmpty();
    }

    /* --------------------------------------------------------------------- *
     *  NavigableMap specific delegations.                                   *
     * --------------------------------------------------------------------- */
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
//     public K lowerKey(K key) {
//         return delegate.lowerKey(key);
//     }

//     @Override
//     public K floorKey(K key) {
//         return delegate.floorKey(key);
//     }

//     @Override
//     public K ceilingKey(K key) {
//         return delegate.ceilingKey(key);
//     }

//     @Override
//     public K higherKey(K key) {
//         return delegate.higherKey(key);
//     }

//     @Override
//     public Entry<K, V> lowerEntry(K key) {
//         return delegate.lowerEntry(key);
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         return delegate.floorEntry(key);
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         return delegate.ceilingEntry(key);
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         return delegate.higherEntry(key);
//     }

//     @Override
//     public Entry<K, V> firstEntry() {
//         return delegate.firstEntry();
//     }

//     @Override
//     public Entry<K, V> lastEntry() {
//         return delegate.lastEntry();
//     }

//     @Override
//     public Entry<K, V> pollFirstEntry() {
//         checkSealed();
//         return delegate.pollFirstEntry();
//     }

//     @Override
//     public Entry<K, V> pollLastEntry() {
//         checkSealed();
//         return delegate.pollLastEntry();
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         return new SealableNavigableMap<>(delegate.descendingMap(), sealedSupplier);
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return delegate.navigableKeySet();
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return delegate.descendingKeySet();
//     }

//     @Override
//     public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         return new SealableNavigableMap<>(delegate.subMap(fromKey, fromInclusive, toKey, toInclusive), sealedSupplier);
//     }

//     @Override
//     public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         return new SealableNavigableMap<>(delegate.headMap(toKey, inclusive), sealedSupplier);
//     }

//     @Override
//     public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         return new SealableNavigableMap<>(delegate.tailMap(fromKey, inclusive), sealedSupplier);
//     }

    /**
     * Returns a view of the portion of this map whose keys are strictly less
     * than {@code toKey}.  The view honours the sealed state.
     *
     * @throws NullPointerException if {@code toKey} is {@code null}
     */
//     @Override
//     public SortedMap<K, V> headMap(K toKey) {
//         if (toKey == null) {
//             throw new NullPointerException();
//         }
//         SortedMap<K, V> sub = delegate.headMap(toKey);
//         return new SealableSortedMapView<>(sub, sealedSupplier);
//     }

//     @Override
//     public SortedMap<K, V> tailMap(K fromKey) {
//         SortedMap<K, V> sub = delegate.tailMap(fromKey);
//         return new SealableSortedMapView<>(sub, sealedSupplier);
//     }

//     @Override
//     public SortedMap<K, V> subMap(K fromKey, K toKey) {
//         SortedMap<K, V> sub = delegate.subMap(fromKey, toKey);
//         return new SealableSortedMapView<>(sub, sealedSupplier);
//     }
}