package com.cedarsoftware.util;

import java.util.Map;
import java.util.NavigableMap;
import java.util.function.Supplier;
import java.util.Comparator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import java.util.TreeMap;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;
import java.util.Collection;
import java.util.SortedMap;
import java.util.NavigableSet;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_lastEntry_Test {

    private NavigableMap<String, Integer> map;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    /**
     * The underlying map that actually stores the data.
     */
//     private final NavigableMap<K, V> navMap;

    /*  Map entry returned by {@link #lastEntry()}. The entry forwards
        {@code setValue} to the underlying map, respecting the sealed state. */
//     private class MutableEntry implements Map.Entry<K, V> {

//         private final K key;

//         MutableEntry(K key) {
            this.key = key;
        }

//         @Override
//         public K getKey() {
//             return key;
//         }

//         @Override
//         public V getValue() {
//             return navMap.get(key);
//         }

//         @Override
//         public V setValue(V value) {
//             ensureUnsealed();
//             return navMap.put(key, value);
//         }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Map.Entry))
                return false;
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
            return (key == null ? e.getKey() == null : key.equals(e.getKey())) && (getValue() == null ? e.getValue() == null : getValue().equals(e.getValue()));
        }

        @Override
        public int hashCode() {
            return (key == null ? 0 : key.hashCode()) ^ (getValue() == null ? 0 : getValue().hashCode());
        }

        @Override
        public String toString() {
            return key + "=" + getValue();
        }
    }

    /**
     * Simple {@link NavigableMap} implementation that returns {@code null}
     * for a {@code null} key instead of throwing {@link NullPointerException}.
     */
    static class ConcurrentNavigableMapNullSafe<K, V> extends java.util.TreeMap<K, V> {

        @Override
        public V get(Object key) {
            if (key == null) {
                return null;
            }
            return super.get(key);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        sealed = false;
        sealedSupplier = () -> sealed;
        map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        sealableMap = new SealableNavigableMap<>(map, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
        sealableMap = null;
        sealedSupplier = null;
    }

    /*  Helper – checks the sealed state and throws if mutation is forbidden. */
    private void ensureUnsealed() {
        if (Boolean.TRUE.equals(sealedSupplier.get()))
            throw new UnsupportedOperationException("Map is sealed");
    }

    @Test
    void testLastEntryWhenUnsealed() {
        Map.Entry<String, Integer> last = sealableMap.lastEntry();
        assertNotNull(last, "lastEntry should not be null for a non‑empty map");
        assertEquals("c", last.getKey(), "The highest key should be 'c'");
        assertEquals(Integer.valueOf(3), last.getValue(), "Value associated with 'c' should be 3");
    }

    @Test
    void testLastEntryMutationThrowsWhenSealed() {
        sealed = true;
        Map.Entry<String, Integer> last = sealableMap.lastEntry();
        assertNotNull(last, "lastEntry should still be returned when sealed");
        assertThrows(UnsupportedOperationException.class, () -> last.setValue(99), "Modifying the entry's value must throw when the map is sealed");
    }

    @Test
    void testLastEntryReturnsNullForEmptyMap() {
        NavigableMap<String, Integer> empty = new ConcurrentNavigableMapNullSafe<>();
        SealableNavigableMap<String, Integer> emptySealable = new SealableNavigableMap<>(empty, sealedSupplier);
        assertNull(emptySealable.lastEntry(), "lastEntry should return null for an empty map");
    }

    @Test
    void testLastEntryEmptyMap_ReturnsNull() {
        NavigableMap<String, Integer> empty = new ConcurrentNavigableMapNullSafe<>();
        SealableNavigableMap<String, Integer> emptySealable = new SealableNavigableMap<>(empty, sealedSupplier);
        assertNull(emptySealable.lastEntry(), "When the underlying map is empty, lastEntry() must return null");
    }

    @Test
    void testLastEntrySingleEntry_ReturnsThatEntry() {
        NavigableMap<String, Integer> single = new ConcurrentNavigableMapNullSafe<>();
        single.put("apple", 1);
        SealableNavigableMap<String, Integer> singleSealable = new SealableNavigableMap<>(single, sealedSupplier);
        Map.Entry<String, Integer> entry = singleSealable.lastEntry();
        assertNotNull(entry, "lastEntry should not be null for a single‑element map");
        assertEquals("apple", entry.getKey(), "Key should be 'apple'");
        assertEquals(Integer.valueOf(1), entry.getValue(), "Value should be 1");
    }

    @Test
    void testLastEntryMultipleEntries_NaturalOrder() {
        NavigableMap<String, Integer> natural = new ConcurrentNavigableMapNullSafe<>();
        natural.put("apple", 1);
        natural.put("banana", 2);
        natural.put("pear", 3);
        SealableNavigableMap<String, Integer> naturalSealable = new SealableNavigableMap<>(natural, sealedSupplier);
        Map.Entry<String, Integer> entry = naturalSealable.lastEntry();
        assertNotNull(entry, "lastEntry should not be null for a non‑empty map");
        assertEquals("pear", entry.getKey(), "With natural ordering, the greatest key is 'pear'");
        assertEquals(Integer.valueOf(3), entry.getValue(), "Corresponding value should be 3");
    }

    @Test
    void testLastEntryWithReversedComparator() {
        Comparator<String> reverse = Comparator.reverseOrder();
        NavigableMap<String, Integer> reversed = new TreeMap<>(reverse);
        reversed.put("apple", 1);
        reversed.put("banana", 2);
        reversed.put("pear", 3);
        SealableNavigableMap<String, Integer> reversedSealable = new SealableNavigableMap<>(reversed, sealedSupplier);
        Map.Entry<String, Integer> entry = reversedSealable.lastEntry();
        assertNotNull(entry, "lastEntry should still return an entry when a custom comparator is used");
        assertEquals("apple", entry.getKey(), "With reversed comparator, lastEntry should be the smallest natural key");
        assertEquals(Integer.valueOf(1), entry.getValue(), "Value for 'apple' should be 1");
    }

    @Test
    void testLastEntryMutableEntryUpdatesUnderlyingMap() {
        Map.Entry<String, Integer> entry = sealableMap.lastEntry();
        assertNotNull(entry, "Entry must be non‑null before mutation");
        assertEquals("c", entry.getKey(), "Initial key should be 'c'");
        assertEquals(Integer.valueOf(3), entry.getValue(), "Initial value should be 3");
        entry.setValue(30);
        assertEquals(Integer.valueOf(30), sealableMap.get("c"), "After setValue, get('c') must return the updated value 30");
        assertEquals(Integer.valueOf(30), map.get("c"), "The original delegate map must also reflect the updated value");
    }

    @Test
    void testLastEntryClassCastExceptionWhenKeysNotComparable() {
        @SuppressWarnings("unchecked")
        NavigableMap rawMap = new java.util.TreeMap();
        rawMap.put(1, "one");
        rawMap.put("b", "two");
        @SuppressWarnings("unchecked")
        SealableNavigableMap<String, Integer> mixedSealable = new SealableNavigableMap<>(rawMap, sealedSupplier);
        assertThrows(ClassCastException.class, mixedSealable::lastEntry, "When keys are not mutually comparable, lastEntry() must throw ClassCastException");
    }

    @Test
    void testLastEntryNullInternalMapThrowsNullPointerException() {
        Supplier<Boolean> dummySupplier = () -> false;
        SealableNavigableMap<String, Integer> nullMapSealable = new SealableNavigableMap<>(null, dummySupplier);
        assertThrows(NullPointerException.class, nullMapSealable::lastEntry, "If the internal navMap is null, lastEntry() must throw NullPointerException");
    }

    /*  NavigableMap specific methods                                            */
//     @Override
//     public Map.Entry<K, V> lastEntry() {
//         Map.Entry<K, V> e = navMap.lastEntry();
//         if (e == null)
//             return null;
//         // Return a mutable wrapper that respects the sealed flag.
//         return new MutableEntry(e.getKey());
//     }

    /*  Delegated read‑only operations                                            */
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
//     public Set<K> keySet() {
//         return navMap.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return navMap.values();
//     }

//     @Override
//     public Set<Map.Entry<K, V>> entrySet() {
//         return navMap.entrySet();
//     }

//     @Override
//     public int size() {
//         return navMap.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return navMap.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return navMap.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return navMap.containsValue(value);
//     }

//     @Override
//     public V get(Object key) {
//         return navMap.get(key);
//     }

//     @Override
//     public K lowerKey(K key) {
//         return navMap.lowerKey(key);
//     }

//     @Override
//     public K floorKey(K key) {
//         return navMap.floorKey(key);
//     }

//     @Override
//     public K ceilingKey(K key) {
//         return navMap.ceilingKey(key);
//     }

//     @Override
//     public K higherKey(K key) {
//         return navMap.higherKey(key);
//     }

//     @Override
//     public Map.Entry<K, V> lowerEntry(K key) {
//         return navMap.lowerEntry(key);
//     }

//     @Override
//     public Map.Entry<K, V> floorEntry(K key) {
//         return navMap.floorEntry(key);
//     }

//     @Override
//     public Map.Entry<K, V> ceilingEntry(K key) {
//         return navMap.ceilingEntry(key);
//     }

//     @Override
//     public Map.Entry<K, V> higherEntry(K key) {
//         return navMap.higherEntry(key);
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         // The descending map must also respect the sealed flag.
//         return new SealableNavigableMap<>(navMap.descendingMap(), sealedSupplier);
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return navMap.navigableKeySet();
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return navMap.descendingKeySet();
//     }

//     @Override
//     public SortedMap<K, V> subMap(K fromKey, K toKey) {
//         return navMap.subMap(fromKey, toKey);
//     }

//     @Override
//     public SortedMap<K, V> headMap(K toKey) {
//         return navMap.headMap(toKey);
//     }

//     @Override
//     public SortedMap<K, V> tailMap(K fromKey) {
//         return navMap.tailMap(fromKey);
//     }

//     @Override
//     public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         return navMap.subMap(fromKey, fromInclusive, toKey, toInclusive);
//     }

//     @Override
//     public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         return navMap.headMap(toKey, inclusive);
//     }

//     @Override
//     public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         return navMap.tailMap(fromKey, inclusive);
//     }

    /*  Mutating operations – honour the sealed flag.                           */
//     @Override
//     public V put(K key, V value) {
//         ensureUnsealed();
//         return navMap.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         ensureUnsealed();
//         return navMap.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         ensureUnsealed();
//         navMap.putAll(m);
//     }

    @Override
    public void clear() {
        ensureUnsealed();
        navMap.clear();
    }

    /*  Miscellaneous – required for Java 8+ collections.                     */
//     @Override
//     public Spliterator<Map.Entry<K, V>> spliterator() {
//         return navMap.spliterator();
//     }
}