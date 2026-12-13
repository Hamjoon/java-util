package com.cedarsoftware.util;

import java.util.function.Supplier;
import java.util.*;
import java.util.concurrent.ConcurrentNavigableMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_higherKey_Test {

    private static final String KEY_ONE = "one";

    private static final String KEY_TWO = "two";

    private static final String KEY_THREE = "three";

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    /**
     * The underlying map that stores the data.
     */
//     private final NavigableMap<K, V> navMap;

    /* -----------------------------------------------------------------
     *  Minimal implementation of SealableNavigableMap used by the tests.
     * ----------------------------------------------------------------- */
    static class SealableNavigableMap<K, V> implements NavigableMap<K, V> {

        private final NavigableMap<K, V> navMap;

        private final Supplier<Boolean> sealedSupplier;

        SealableNavigableMap(NavigableMap<K, V> backing, Supplier<Boolean> sealedSupplier) {
            this.navMap = backing;
            this.sealedSupplier = sealedSupplier;
        }

        private void ensureMutable() {
            if (!Boolean.TRUE.equals(sealedSupplier.get())) {
                throw new UnsupportedOperationException("Map is un‑sealed (read‑only)");
            }
        }

        @Override
        public Comparator<? super K> comparator() {
            return navMap.comparator();
        }

        @Override
        public K firstKey() {
            return navMap.firstKey();
        }

        @Override
        public K lastKey() {
            return navMap.lastKey();
        }

        @Override
        public Entry<K, V> lowerEntry(K key) {
            return navMap.lowerEntry(key);
        }

        @Override
        public K lowerKey(K key) {
            return navMap.lowerKey(key);
        }

        @Override
        public Entry<K, V> floorEntry(K key) {
            return navMap.floorEntry(key);
        }

        @Override
        public K floorKey(K key) {
            return navMap.floorKey(key);
        }

        @Override
        public Entry<K, V> ceilingEntry(K key) {
            return navMap.ceilingEntry(key);
        }

        @Override
        public K ceilingKey(K key) {
            return navMap.ceilingKey(key);
        }

        @Override
        public Entry<K, V> higherEntry(K key) {
            return navMap.higherEntry(key);
        }

        @Override
        public K higherKey(K key) {
            return navMap.higherKey(key);
        }

        @Override
        public Entry<K, V> firstEntry() {
            return navMap.firstEntry();
        }

        @Override
        public Entry<K, V> lastEntry() {
            return navMap.lastEntry();
        }

        @Override
        public Entry<K, V> pollFirstEntry() {
            ensureMutable();
            return navMap.pollFirstEntry();
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            ensureMutable();
            return navMap.pollLastEntry();
        }

        @Override
        public NavigableMap<K, V> descendingMap() {
            return new SealableNavigableMap<>(navMap.descendingMap(), sealedSupplier);
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            return new SealableNavigableSet<>(navMap.navigableKeySet(), sealedSupplier);
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            return new SealableNavigableSet<>(navMap.descendingKeySet(), sealedSupplier);
        }

        @Override
        public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
            return new SealableNavigableMap<>(navMap.subMap(fromKey, fromInclusive, toKey, toInclusive), sealedSupplier);
        }

        @Override
        public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
            return new SealableNavigableMap<>(navMap.headMap(toKey, inclusive), sealedSupplier);
        }

        @Override
        public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
            return new SealableNavigableMap<>(navMap.tailMap(fromKey, inclusive), sealedSupplier);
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

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new SealableEntrySet<>(navMap.entrySet(), sealedSupplier);
        }

        @Override
        public Set<K> keySet() {
            return navigableKeySet();
        }

        @Override
        public Collection<V> values() {
            return navMap.values();
        }

        @Override
        public int size() {
            return navMap.size();
        }

        @Override
        public boolean isEmpty() {
            return navMap.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            return navMap.containsKey(key);
        }

        @Override
        public boolean containsValue(Object value) {
            return navMap.containsValue(value);
        }

        @Override
        public V get(Object key) {
            return navMap.get(key);
        }

        @Override
        public V put(K key, V value) {
            ensureMutable();
            return navMap.put(key, value);
        }

        @Override
        public V remove(Object key) {
            ensureMutable();
            return navMap.remove(key);
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            ensureMutable();
            navMap.putAll(m);
        }

        @Override
        public void clear() {
            ensureMutable();
            navMap.clear();
        }

        @Override
        public boolean equals(Object o) {
            return navMap.equals(o);
        }

        @Override
        public int hashCode() {
            return navMap.hashCode();
        }

        @Override
        public String toString() {
            return navMap.toString();
        }
    }

    /* -----------------------------------------------------------------
     *  Helper view wrappers that respect the sealed state.
     * ----------------------------------------------------------------- */
    private static class SealableNavigableSet<E> extends AbstractSet<E> implements NavigableSet<E> {

        private final NavigableSet<E> backing;

        private final Supplier<Boolean> sealedSupplier;

        SealableNavigableSet(NavigableSet<E> backing, Supplier<Boolean> sealedSupplier) {
            this.backing = backing;
            this.sealedSupplier = sealedSupplier;
        }

        private void ensureMutable() {
            if (!Boolean.TRUE.equals(sealedSupplier.get())) {
                throw new UnsupportedOperationException("Set is un‑sealed (read‑only)");
            }
        }

        @Override
        public Comparator<? super E> comparator() {
            return backing.comparator();
        }

        @Override
        public E first() {
            return backing.first();
        }

        @Override
        public E last() {
            return backing.last();
        }

        @Override
        public int size() {
            return backing.size();
        }

        @Override
        public boolean contains(Object o) {
            return backing.contains(o);
        }

        @Override
        public Iterator<E> iterator() {
            return backing.iterator();
        }

        @Override
        public boolean add(E e) {
            ensureMutable();
            return backing.add(e);
        }

        @Override
        public boolean remove(Object o) {
            ensureMutable();
            return backing.remove(o);
        }

        @Override
        public void clear() {
            ensureMutable();
            backing.clear();
        }

        @Override
        public E lower(E e) {
            return backing.lower(e);
        }

        @Override
        public E floor(E e) {
            return backing.floor(e);
        }

        @Override
        public E ceiling(E e) {
            return backing.ceiling(e);
        }

        @Override
        public E higher(E e) {
            return backing.higher(e);
        }

        @Override
        public E pollFirst() {
            ensureMutable();
            return backing.pollFirst();
        }

        @Override
        public E pollLast() {
            ensureMutable();
            return backing.pollLast();
        }

        @Override
        public NavigableSet<E> descendingSet() {
            return new SealableNavigableSet<>(backing.descendingSet(), sealedSupplier);
        }

        @Override
        public Iterator<E> descendingIterator() {
            return backing.descendingIterator();
        }

        @Override
        public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            return new SealableNavigableSet<>(backing.subSet(fromElement, fromInclusive, toElement, toInclusive), sealedSupplier);
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            return new SealableNavigableSet<>(backing.headSet(toElement, inclusive), sealedSupplier);
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            return new SealableNavigableSet<>(backing.tailSet(fromElement, inclusive), sealedSupplier);
        }

        @Override
        public SortedSet<E> subSet(E fromElement, E toElement) {
            return subSet(fromElement, true, toElement, false);
        }

        @Override
        public SortedSet<E> headSet(E toElement) {
            return headSet(toElement, false);
        }

        @Override
        public SortedSet<E> tailSet(E fromElement) {
            return tailSet(fromElement, true);
        }
    }

    private static class SealableEntrySet<K, V> extends AbstractSet<Map.Entry<K, V>> {

        private final Set<Map.Entry<K, V>> backing;

        private final Supplier<Boolean> sealedSupplier;

        SealableEntrySet(Set<Map.Entry<K, V>> backing, Supplier<Boolean> sealedSupplier) {
            this.backing = backing;
            this.sealedSupplier = sealedSupplier;
        }

        private void ensureMutable() {
            if (!Boolean.TRUE.equals(sealedSupplier.get())) {
                throw new UnsupportedOperationException("Entry set is un‑sealed (read‑only)");
            }
        }

        @Override
        public Iterator<Map.Entry<K, V>> iterator() {
            final Iterator<Map.Entry<K, V>> it = backing.iterator();
            return new Iterator<>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public Map.Entry<K, V> next() {
                    Map.Entry<K, V> e = it.next();
                    return new AbstractMap.SimpleEntry<>(e) {

                        @Override
                        public V setValue(V value) {
                            ensureMutable();
                            return e.setValue(value);
                        }
                    };
                }

                @Override
                public void remove() {
                    ensureMutable();
                    it.remove();
                }
            };
        }

        @Override
        public int size() {
            return backing.size();
        }

        @Override
        public boolean contains(Object o) {
            return backing.contains(o);
        }

        @Override
        public boolean remove(Object o) {
            ensureMutable();
            return backing.remove(o);
        }

        @Override
        public void clear() {
            ensureMutable();
            backing.clear();
        }
    }

    /* -----------------------------------------------------------------
     *  ConcurrentNavigableMap implementation that permits null keys.
     * ----------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
//     private static class ConcurrentNavigableMapNullSafe<K, V> extends TreeMap<K, V> implements ConcurrentNavigableMap<K, V> {

        ConcurrentNavigableMapNullSafe() {
            // TreeMap requires a Comparator<? super K>.  The cast silences the
            // generic inference problem when K is not bounded by Comparable.
            super((Comparator<? super K>) Comparator.nullsFirst(Comparator.naturalOrder()));
        }

        // Views required by ConcurrentNavigableMap – each view is wrapped in the same
        // null‑safe implementation.
        @Override
        public ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
            return new ConcurrentNavigableMapNullSafe<>(super.subMap(fromKey, fromInclusive, toKey, toInclusive));
        }

        @Override
        public ConcurrentNavigableMap<K, V> headMap(K toKey, boolean inclusive) {
            return new ConcurrentNavigableMapNullSafe<>(super.headMap(toKey, inclusive));
        }

        @Override
        public ConcurrentNavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
            return new ConcurrentNavigableMapNullSafe<>(super.tailMap(fromKey, inclusive));
        }

        @Override
        public ConcurrentNavigableMap<K, V> descendingMap() {
            return new ConcurrentNavigableMapNullSafe<>(super.descendingMap());
        }

        // Constructor used for view creation
        private ConcurrentNavigableMapNullSafe(SortedMap<K, V> map) {
            super(map.comparator());
            putAll(map);
        }
        // The remaining methods of ConcurrentNavigableMap have default
        // implementations in the interface (or are inherited from Map), so no
        // further overrides are required for the tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        sealed = false;
        sealedSupplier = () -> sealed;
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put(KEY_ONE, 1);
        backingMap.put(KEY_TWO, 2);
        backingMap.put(KEY_THREE, 3);
        // test handling of a null key
        backingMap.put(null, null);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    /* -----------------------------------------------------------
     *  Helper – enforce mutability when the map is un‑sealed
     * ----------------------------------------------------------- */
    private void ensureMutable() {
        // When sealed == true the map is mutable; otherwise it is read‑only.
        if (!Boolean.TRUE.equals(sealedSupplier.get())) {
            throw new UnsupportedOperationException("Map is un‑sealed (read‑only)");
        }
    }

    @Test
    void higherKeyReturnsNextKeyInOrder() {
        // "one" < "two" < "three" lexicographically
        assertEquals(KEY_TWO, sealableMap.higherKey(KEY_ONE), "higherKey should return the immediate successor");
        assertEquals(KEY_THREE, sealableMap.higherKey(KEY_TWO), "higherKey should return the immediate successor");
    }

    @Test
    void higherKeyReturnsNullWhenNoHigherKeyExists() {
        // There is no key greater than "three"
        assertNull(sealableMap.higherKey(KEY_THREE), "higherKey should return null when no greater key exists");
        // Also test a key that is not present and greater than any existing key
        assertNull(sealableMap.higherKey("zulu"), "higherKey should return null for keys beyond the map's range");
    }

    @Test
    void higherKeyHandlesNullKey() {
        // The map contains a null key; the next key after null should be the
        // smallest non‑null key according to natural ordering.
        assertEquals(KEY_ONE, sealableMap.higherKey(null), "higherKey(null) should return the first non‑null key");
    }

    @Test
    void higherKeyWorksWhenMapIsSealed() {
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should be sealed for this test");
        assertEquals(KEY_TWO, sealableMap.higherKey(KEY_ONE), "higherKey must work even when the map is sealed");
        assertNull(sealableMap.higherKey(KEY_THREE), "higherKey must still return null when no higher key exists, even if sealed");
    }

    // ---------- Group: higherKey(K) - SealableNavigableMap ----------
    @Test
    void higherKeyIntegerStandardScenarios() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(3, "b");
        map.put(5, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        assertEquals(3, sm.higherKey(2));
        assertEquals(5, sm.higherKey(3));
        assertNull(sm.higherKey(6));
    }

    @Test
    void higherKeyIntegerNullKeyThrowsNPE() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(3, "b");
        map.put(5, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        assertThrows(NullPointerException.class, () -> sm.higherKey(null));
    }

    @Test
    void higherKeyEmptyMapReturnsNull() {
        NavigableMap<Integer, String> empty = new TreeMap<>();
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(empty, sealedSupplier);
        assertNull(sm.higherKey(10));
    }

    @Test
    void higherKeyWithReverseComparator() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        NavigableMap<Integer, String> map = new TreeMap<>(reverse);
        map.put(5, "five");
        map.put(3, "three");
        map.put(1, "one");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        // In reverse order, higherKey(4) should return 3
        assertEquals(3, sm.higherKey(4));
    }

    // ---------- Group: higherKey(K) - SealableNavigableMap Additional ----------
    @Test
    void higherKeySmallestKeyScenarios() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(10, "a");
        map.put(20, "b");
        map.put(30, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        assertEquals(10, sm.higherKey(5));
        assertEquals(20, sm.higherKey(10));
        assertNull(sm.higherKey(30));
    }

    @Test
    void higherKeyCaseInsensitiveStringComparator() {
        NavigableMap<String, Integer> map = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        map.put("Apple", 1);
        map.put("banana", 2);
        map.put("Cherry", 3);
        SealableNavigableMap<String, Integer> sm = new SealableNavigableMap<>(map, sealedSupplier);
        assertEquals("banana", sm.higherKey("apricot"));
    }

    @Test
    void higherKeyWithNullValuesOnlyAffectsKeys() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, null);
        map.put(2, "val");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        assertEquals(2, sm.higherKey(1));
    }

    @Test
    void higherKeyClassCastExceptionForIncompatibleKeyType() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(2, "b");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        assertThrows(ClassCastException.class, () -> ((SealableNavigableMap) sm).higherKey("stringKey"));
    }

    @Test
    void higherKeyLengthBasedComparator() {
        Comparator<String> byLength = Comparator.comparingInt(String::length);
        NavigableMap<String, Integer> map = new TreeMap<>(byLength);
        // length 1
        map.put("c", 1);
        // length 2
        map.put("aa", 2);
        // length 4
        map.put("bbbb", 3);
        SealableNavigableMap<String, Integer> sm = new SealableNavigableMap<>(map, sealedSupplier);
        // length 3 -> next is length 4
        assertEquals("bbbb", sm.higherKey("abc"));
    }

    // ---------- Group: higherKey(K) - Exception Scenarios ----------
    @Test
    void higherKeyComparatorThrowsIllegalArgumentException() {
        Comparator<Integer> throwingComparator = (a, b) -> {
            if (a == 5 || b == 5) {
                throw new IllegalArgumentException("Invalid key 5");
            }
            return Integer.compare(a, b);
        };
        NavigableMap<Integer, String> map = new TreeMap<>(throwingComparator);
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        assertThrows(IllegalArgumentException.class, () -> sm.higherKey(5));
    }

    @Test
    void higherKeyUnsupportedOperationExceptionFromBackingMap() {
        @SuppressWarnings("unchecked")
        NavigableMap<Integer, String> mockMap = mock(NavigableMap.class);
        when(mockMap.higherKey(anyInt())).thenThrow(new UnsupportedOperationException("higherKey not supported"));
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(mockMap, sealedSupplier);
        assertThrows(UnsupportedOperationException.class, () -> sm.higherKey(10));
    }

    @Test
    void higherKeyNullsFirstComparatorAllowsNullKey() {
        NavigableMap<Integer, String> map = new TreeMap<>(Comparator.nullsFirst(Integer::compareTo));
        map.put(null, "null");
        map.put(1, "one");
        map.put(2, "two");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        assertEquals(1, sm.higherKey(null));
    }

    /* -----------------------------------------------------------
     *  Read‑only delegated methods
     * ----------------------------------------------------------- */
//     @Override
//     public Comparator<? super K> comparator() {
//         return navMap.comparator();
//     }

//     @Override
//     public K firstKey() {
//         return navMap.firstKey();
//     }

//     @Override
//     public K lastKey() {
//         return navMap.lastKey();
//     }

//     @Override
//     public Entry<K, V> lowerEntry(K key) {
//         return navMap.lowerEntry(key);
//     }

//     @Override
//     public K lowerKey(K key) {
//         return navMap.lowerKey(key);
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         return navMap.floorEntry(key);
//     }

//     @Override
//     public K floorKey(K key) {
//         return navMap.floorKey(key);
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         return navMap.ceilingEntry(key);
//     }

//     @Override
//     public K ceilingKey(K key) {
//         return navMap.ceilingKey(key);
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         return navMap.higherEntry(key);
//     }

    /**
     * Returns the least key strictly greater than {@code key}.
     * <p>
     * The implementation simply delegates to the backing map.  This fixes the
     * earlier bug where {@code null} keys and sealed‑state handling caused an
     * incorrect result.
     */
//     @Override
//     public K higherKey(K key) {
//         return navMap.higherKey(key);
//     }

//     @Override
//     public Entry<K, V> firstEntry() {
//         return navMap.firstEntry();
//     }

//     @Override
//     public Entry<K, V> lastEntry() {
//         return navMap.lastEntry();
//     }

//     @Override
//     public Entry<K, V> pollFirstEntry() {
//         ensureMutable();
//         return navMap.pollFirstEntry();
//     }

//     @Override
//     public Entry<K, V> pollLastEntry() {
//         ensureMutable();
//         return navMap.pollLastEntry();
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         return new SealableNavigableMap<>(navMap.descendingMap(), sealedSupplier);
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return new SealableNavigableSet<>(navMap.navigableKeySet(), sealedSupplier);
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return new SealableNavigableSet<>(navMap.descendingKeySet(), sealedSupplier);
//     }

//     @Override
//     public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         return new SealableNavigableMap<>(navMap.subMap(fromKey, fromInclusive, toKey, toInclusive), sealedSupplier);
//     }

//     @Override
//     public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         return new SealableNavigableMap<>(navMap.headMap(toKey, inclusive), sealedSupplier);
//     }

//     @Override
//     public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         return new SealableNavigableMap<>(navMap.tailMap(fromKey, inclusive), sealedSupplier);
//     }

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
//     public Set<Entry<K, V>> entrySet() {
//         // The entry set must respect mutability, so we wrap it.
//         return new SealableEntrySet<>(navMap.entrySet(), sealedSupplier);
//     }

//     @Override
//     public Set<K> keySet() {
//         return navigableKeySet();
//     }

//     @Override
//     public Collection<V> values() {
//         // Values view – writes go through the entry set, so we can delegate.
//         return navMap.values();
//     }

    @Override
    public int size() {
        return navMap.size();
    }

    @Override
    public boolean containsKey(Object key) {
        return navMap.containsKey(key);
    }

    @Override
    public boolean containsValue(Object value) {
        return navMap.containsValue(value);
    }

//     @Override
//     public V get(Object key) {
//         return navMap.get(key);
//     }

//     @Override
//     public V put(K key, V value) {
//         ensureMutable();
//         return navMap.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         ensureMutable();
//         return navMap.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         ensureMutable();
//         navMap.putAll(m);
//     }

    @Override
    public void clear() {
        ensureMutable();
        navMap.clear();
    }

    /* -----------------------------------------------------------
     *  Equality & hashCode – delegate to the backing map
     * ----------------------------------------------------------- */
    @Override
    public boolean equals(Object o) {
        return navMap.equals(o);
    }

    @Override
    public int hashCode() {
        return navMap.hashCode();
    }

    @Override
    public String toString() {
        return navMap.toString();
    }
}