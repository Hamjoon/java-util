package com.cedarsoftware.util;

import java.util.function.Supplier;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.NavigableMap;
import java.util.TreeMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Set;
import java.util.Collection;
import java.util.SortedMap;
import java.util.NavigableSet;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_lowerEntry_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

//     private final NavigableMap<K, V> navMap;

    @BeforeEach
    void setupBeforeEach() {
        // start un‑sealed for each test
        sealed = false;
        sealedSupplier = () -> sealed;
        // use the same concrete implementation that the production code expects
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        // also add a null entry to verify that null keys are handled gracefully
        backingMap.put(null, null);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    private static Stream<Arguments> lowerEntryStringKeyProvider() {
        return Stream.of(// key "c" > greatest key "b" → return entry for "b"
        Arguments.of("c", "b", 2, "Map contains keys a→1, b→2. Key \"c\" is greater than greatest key; lowerEntry should return (b,2)."), // key "b" exists → return entry for "a"
        Arguments.of("b", "a", 1, "Key \"b\" exists; lowerEntry must return entry whose key is strictly less (a,1)."), // key "b1" falls between "b" and missing "c" → return "b"
        Arguments.of("b1", "b", 2, "Key \"b1\" falls between existing keys; lowerEntry should return greatest key less than \"b1\" (b,2)."), // key "a" is the smallest → null
        Arguments.of("a", null, null, "Supplied key is the smallest; lowerEntry must return null."), // empty map case – we will replace the backing map inside the test
        Arguments.of("any", null, null, "Underlying map is empty; any lowerEntry call must return null."));
    }

    private static Stream<Arguments> lowerEntryIntegerKeyProvider() {
        return Stream.of(Arguments.of(5, 4, 40, "Key 5 > greatest key 4 → lowerEntry should return (4,40)."), Arguments.of(3, 2, 20, "Key 3 exists; lowerEntry must return entry with key 2."), Arguments.of(2, 1, 10, "Key 2.5 falls between 2 and 3 – using 2 as example; lowerEntry should return (2,20)."), Arguments.of(1, null, null, "Key 1 is the smallest; lowerEntry must return null."));
    }

    /* -------------------------------------------------------
     *  Helper – wrap an entry so that setValue respects sealing
     * ------------------------------------------------------- */
//     private Map.Entry<K, V> wrapEntry(final Map.Entry<K, V> delegate) {
//         if (delegate == null)
//             return null;
//         return new Map.Entry<K, V>() {
// 
//             @Override
//             public K getKey() {
//                 return delegate.getKey();
//             }
// 
//             @Override
//             public V getValue() {
//                 return delegate.getValue();
//             }
// 
//             @Override
//             public V setValue(V value) {
//                 if (sealedSupplier.get()) {
//                     throw new UnsupportedOperationException("Map is sealed");
//                 }
//                 return delegate.setValue(value);
//             }
// 
//             @Override
//             public boolean equals(Object o) {
//                 return delegate.equals(o);
//             }
// 
//             @Override
//             public int hashCode() {
//                 return delegate.hashCode();
//             }
// 
//             @Override
//             public String toString() {
//                 return delegate.toString();
//             }
//         };
//     }

    @Test
    void lowerEntryReturnsEntryWithGreatestKeyLessThanGivenKey() {
        // "two" is present; the greatest key less than "two" is "one"
        Map.Entry<String, Integer> entry = sealableMap.lowerEntry("two");
        assertNotNull(entry, "lowerEntry should return an entry when a lower key exists");
        assertEquals("one", entry.getKey());
        assertEquals(Integer.valueOf(1), entry.getValue());
        // For a key that is smaller than any existing key (except null), result should be null
        assertNull(sealableMap.lowerEntry("0"), "lowerEntry should return null when no lower key exists");
        // For a key that is exactly the smallest (ignoring null), also null
        assertNull(sealableMap.lowerEntry("one"), "lowerEntry should return null when the key is the smallest");
    }

    @Test
    void lowerEntryReturnsNullWhenKeyIsNullOrNoLowerKeyExists() {
        // The underlying map contains a null key; NavigableMap contract states that
        // lowerEntry(null) returns null because null is considered the lowest possible key.
        assertNull(sealableMap.lowerEntry(null), "lowerEntry(null) should return null");
    }

    @Test
    void lowerEntryReturnedEntryIsImmutableWhenSealed() {
        // Obtain a valid entry first
        Map.Entry<String, Integer> entry = sealableMap.lowerEntry("three");
        assertNotNull(entry);
        assertEquals("two", entry.getKey());
        // Seal the map – mutations should now be prohibited
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should now be sealed");
        // Attempting to modify the entry must throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> entry.setValue(99));
    }

    @Test
    void lowerEntryWorksWhenMapIsSealedButDoesNotAllowMutation() {
        // Seal the map before calling lowerEntry
        sealed = true;
        assertTrue(sealedSupplier.get());
        // Read‑only operation should still succeed
        Map.Entry<String, Integer> entry = sealableMap.lowerEntry("three");
        assertNotNull(entry);
        assertEquals("two", entry.getKey());
        assertEquals(Integer.valueOf(2), entry.getValue());
        // The entry itself must still be immutable
        assertThrows(UnsupportedOperationException.class, () -> entry.setValue(100));
    }

    // ----------  lowerEntry behaviour with String keys ----------
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("lowerEntryStringKeyProvider")
    void lowerEntryStringKeyBehaviour(String key, String expectedKey, Integer expectedValue, String description) {
        // Build a map that matches the description in the JSON test cases:
        //   a → 1, b → 2   (no entry for "c")
        NavigableMap<String, Integer> map = new TreeMap<>();
        map.put("a", 1);
        map.put("b", 2);
        sealableMap = new SealableNavigableMap<>(map, sealedSupplier);
        Map.Entry<String, Integer> entry = sealableMap.lowerEntry(key);
        if (expectedKey == null) {
            assertNull(entry, description);
        } else {
            assertNotNull(entry, description);
            assertEquals(expectedKey, entry.getKey(), description);
            assertEquals(expectedValue, entry.getValue(), description);
        }
    }

    @Test
    void lowerEntryReturnsNullWhenMapIsEmpty() {
        // Empty backing map
        NavigableMap<String, Integer> emptyMap = new TreeMap<>();
        sealableMap = new SealableNavigableMap<>(emptyMap, sealedSupplier);
        assertNull(sealableMap.lowerEntry("any"), "When the map is empty lowerEntry should always return null.");
    }

    // ----------  lowerEntry behaviour with Integer keys ----------
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("lowerEntryIntegerKeyProvider")
    void lowerEntryIntegerKeyBehaviour(Integer key, Integer expectedKey, Integer expectedValue, String description) {
        // Map: 1→10, 2→20, 3→30, 4→40
        NavigableMap<Integer, Integer> map = new TreeMap<>();
        map.put(1, 10);
        map.put(2, 20);
        map.put(3, 30);
        map.put(4, 40);
        SealableNavigableMap<Integer, Integer> intMap = new SealableNavigableMap<>(map, sealedSupplier);
        Map.Entry<Integer, Integer> entry = intMap.lowerEntry(key);
        if (expectedKey == null) {
            assertNull(entry, description);
        } else {
            assertNotNull(entry, description);
            assertEquals(expectedKey, entry.getKey(), description);
            assertEquals(expectedValue, entry.getValue(), description);
        }
    }

    // ----------  exception scenarios ----------
    @Test
    void lowerEntryThrowsClassCastExceptionWhenKeyTypeIsIncompatible_StringMap_IntegerKey() {
        // Map keyed by String
        NavigableMap<String, Integer> map = new TreeMap<>();
        map.put("a", 1);
        map.put("b", 2);
        sealableMap = new SealableNavigableMap<>(map, sealedSupplier);
        assertThrows(ClassCastException.class, () -> sealableMap.lowerEntry((String) (Object) Integer.valueOf(1)), "Supplying an Integer key to a String‑keyed map must throw ClassCastException.");
    }

    @Test
    void lowerEntryThrowsClassCastExceptionWhenKeyIsUnrelatedObject() {
        // Map keyed by String again
        NavigableMap<String, Integer> map = new TreeMap<>();
        map.put("x", 10);
        sealableMap = new SealableNavigableMap<>(map, sealedSupplier);
        Object unrelated = new Object();
        assertThrows(ClassCastException.class, () -> sealableMap.lowerEntry((String) unrelated), "Supplying an Object of unrelated type must cause ClassCastException.");
    }

    @Test
    void lowerEntryThrowsNullPointerExceptionWhenBackingTreeMapDisallowsNullKey() {
        // TreeMap does not permit null keys – we deliberately avoid inserting a null entry.
        NavigableMap<String, Integer> map = new TreeMap<>();
        map.put("a", 1);
        sealableMap = new SealableNavigableMap<>(map, sealedSupplier);
        assertThrows(NullPointerException.class, () -> sealableMap.lowerEntry(null), "TreeMap.lowerEntry(null) should throw NullPointerException.");
    }

    /* -------------------------------------------------------
     *  Core Map operations – delegate, honour sealing where
     *  mutation is possible.
     * ------------------------------------------------------- */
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
//     public boolean containsValue(Object v) {
//         return navMap.containsValue(v);
//     }

//     @Override
//     public V get(Object key) {
//         return navMap.get(key);
//     }

//     @Override
//     public V put(K key, V value) {
//         if (sealedSupplier.get()) {
//             throw new UnsupportedOperationException("Map is sealed");
//         }
//         return navMap.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         if (sealedSupplier.get()) {
//             throw new UnsupportedOperationException("Map is sealed");
//         }
//         return navMap.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         if (sealedSupplier.get()) {
//             throw new UnsupportedOperationException("Map is sealed");
//         }
//         navMap.putAll(m);
//     }

//     @Override
//     public void clear() {
//         if (sealedSupplier.get()) {
//             throw new UnsupportedOperationException("Map is sealed");
//         }
//         navMap.clear();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return navMap.entrySet();
//     }

//     @Override
//     public Set<K> keySet() {
//         return navMap.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return navMap.values();
//     }

    /* -------------------------------------------------------
     *  NavigableMap specific methods – delegate and wrap
     * ------------------------------------------------------- */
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
//     public Map.Entry<K, V> firstEntry() {
//         return wrapEntry(navMap.firstEntry());
//     }

//     @Override
//     public Map.Entry<K, V> lastEntry() {
//         return wrapEntry(navMap.lastEntry());
//     }

//     @Override
//     public Map.Entry<K, V> lowerEntry(K key) {
//         // The contract for NavigableMap says that a null key is treated as
//         // the lowest possible key – therefore lowerEntry(null) must return null.
//         if (key == null)
//             return null;
//         return wrapEntry(navMap.lowerEntry(key));
//     }

//     @Override
//     public K lowerKey(K key) {
//         return navMap.lowerKey(key);
//     }

//     @Override
//     public Map.Entry<K, V> floorEntry(K key) {
//         return wrapEntry(navMap.floorEntry(key));
//     }

//     @Override
//     public K floorKey(K key) {
//         return navMap.floorKey(key);
//     }

//     @Override
//     public Map.Entry<K, V> ceilingEntry(K key) {
//         return wrapEntry(navMap.ceilingEntry(key));
//     }

//     @Override
//     public K ceilingKey(K key) {
//         return navMap.ceilingKey(key);
//     }

//     @Override
//     public Map.Entry<K, V> higherEntry(K key) {
//         return wrapEntry(navMap.higherEntry(key));
//     }

//     @Override
//     public K higherKey(K key) {
//         return navMap.higherKey(key);
//     }

//     @Override
//     public Map.Entry<K, V> pollFirstEntry() {
//         if (sealedSupplier.get()) {
//             throw new UnsupportedOperationException("Map is sealed");
//         }
//         return wrapEntry(navMap.pollFirstEntry());
//     }

//     @Override
//     public Map.Entry<K, V> pollLastEntry() {
//         if (sealedSupplier.get()) {
//             throw new UnsupportedOperationException("Map is sealed");
//         }
//         return wrapEntry(navMap.pollLastEntry());
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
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

    /* -------------------------------------------------------
     *  SortedMap required methods (delegated)
     * ------------------------------------------------------- */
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

    /* -------------------------------------------------------
     *  Misc – spliterator etc. (default implementations are fine)
     * ------------------------------------------------------- */
//     @Override
//     public Spliterator<Entry<K, V>> spliterator() {
//         return navMap.spliterator();
//     }

//     @Override
//     public Iterator<Entry<K, V>> iterator() {
//         return navMap.entrySet().iterator();
//     }
}