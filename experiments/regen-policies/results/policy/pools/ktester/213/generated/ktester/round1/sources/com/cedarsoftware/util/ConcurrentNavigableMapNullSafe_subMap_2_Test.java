package com.cedarsoftware.util;

import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Comparator;
import java.util.Set;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collection;
import java.util.AbstractMap;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_subMap_2_Test {

    /**
     * The map under test – a fresh instance for each test method.
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * Populate the map with a deterministic set of keys (including a null key).
     */
    private static final Map<String, Integer> SAMPLE_DATA = new LinkedHashMap<>();

    /**
     * sentinel used to represent a real {@code null} key
     */
    private static final Object NULL_KEY = new Object();

    /**
     * comparator supplied by the user (may be {@code null})
     */
//     private final Comparator<? super K> userComparator;

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
        SAMPLE_DATA.forEach(map::put);
    }

    @AfterEach
    void teardownAfterEach() {
        map.clear();
    }

    /**
     * Helper to create a map that also contains key "e" → 5 (used by several cases).
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> mapWithE() {
        ConcurrentNavigableMapNullSafe<String, Integer> m = new ConcurrentNavigableMapNullSafe<>();
        SAMPLE_DATA.forEach(m::put);
        m.put("e", 5);
        return m;
    }

    static Stream<Arguments> validRangeProvider() {
        return Stream.of(// from "b" to "e" → should contain b,c,d (e exclusive)
        Arguments.of("b", "e", Map.of("b", 2, "c", 3, "d", 4)), // from "c" to "c" → empty because upper bound exclusive
        Arguments.of("c", "c", Map.of()), // from null to "c" → null inclusive, then a,b (c exclusive)
        Arguments.of(null, "c", Map.of(null, 99, "a", 1, "b", 2)), // from "b" to null → everything after "b" except the null sentinel
        Arguments.of("b", null, Map.of("b", 2, "c", 3, "d", 4, "e", 5, null, 99)));
    }

    static Stream<Arguments> invalidRangeProvider() {
        return Stream.of(// fromKey > toKey
        Arguments.of("e", "b"), // null lower bound with smaller upper bound
        Arguments.of(null, "a"));
    }

    static Stream<Arguments> nonExistentKeysProvider() {
        return Stream.of(// both keys beyond existing range → empty
        Arguments.of("x", "z", Map.of()), // toKey beyond all keys → whole tail including null
        Arguments.of("a", "z", Map.of("a", 1, "b", 2, "c", 3, "d", 4, "e", 5, null, 99)));
    }

    /**
     * -----------------------------------------------------------------
     *  Internal helpers
     *  -----------------------------------------------------------------
     */
    private static Comparator<Object> internalComparator(Comparator<? super Object> userComp) {
        if (userComp != null) {
            @SuppressWarnings("unchecked")
            Comparator<Object> uc = (Comparator<Object>) userComp;
            return (o1, o2) -> {
                if (o1 == NULL_KEY)
                    return 1;
                if (o2 == NULL_KEY)
                    return -1;
                return uc.compare(o1, o2);
            };
        } else {
            return (o1, o2) -> {
                if (o1 == NULL_KEY)
                    return 1;
                if (o2 == NULL_KEY)
                    return -1;
                @SuppressWarnings("unchecked")
                Comparable<Object> c1 = (Comparable<Object>) o1;
                return c1.compareTo(o2);
            };
        }
    }

    private Object maskNullKey(Object key) {
        return key == null ? NULL_KEY : key;
    }

    /**
     * Verify that a normal range (fromKey inclusive, toKey exclusive) returns the expected entries.
     */
//     @Test
//     void testSubMapBasicRange() {
//         ConcurrentNavigableMap<String, Integer> sub = map.subMap("b", "d");
//         assertEquals(2, sub.size(), "Sub‑map should contain exactly two entries");
//         assertTrue(sub.containsKey("b"));
//         assertTrue(sub.containsKey("c"));
//         assertFalse(sub.containsKey("d"));
//         assertFalse(sub.containsKey(null));
//         assertEquals(Integer.valueOf(2), sub.get("b"));
//         assertEquals(Integer.valueOf(3), sub.get("c"));
//     }

    /**
     * When the upper bound is {@code null}, the sub‑map should contain all keys after the lower bound,
     * but not the null key itself (because the {@code toKey} is exclusive and null is considered the last key).
     */
//     @Test
//     void testSubMapToNullKeyExclusive() {
//         ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", null);
//         List<String> expectedKeys = Arrays.asList("b", "c", "d");
//         assertEquals(expectedKeys.size(), sub.size());
//         assertIterableEquals(expectedKeys, new ArrayList<>(sub.keySet()));
//         assertFalse(sub.containsKey(null));
//     }

    /**
     * When the lower bound is {@code null}, the sub‑map should be empty because null is the greatest key.
     */
//     @Test
//     void testSubMapFromNullKeyResultsInEmpty() {
//         ConcurrentNavigableMap<String, Integer> sub = map.subMap(null, "c");
//         assertTrue(sub.isEmpty(), "Sub‑map starting from null (the greatest key) must be empty");
//     }

    /**
     * If {@code fromKey} is greater than {@code toKey} according to the map's ordering,
     * the resulting sub‑map must be empty.
     */
//     @Test
//     void testSubMapFromKeyGreaterThanToKey() {
//         ConcurrentNavigableMap<String, Integer> sub = map.subMap("c", "b");
//         assertTrue(sub.isEmpty(), "Sub‑map with fromKey > toKey should be empty");
//     }

    /**
     * Verify that the returned sub‑map is a live view: modifications to the original map are reflected
     * in the sub‑map and vice‑versa (within the bounds of the view).
     */
//     @Test
//     void testSubMapIsLiveView() {
//         ConcurrentNavigableMap<String, Integer> sub = map.subMap("b", "d");
//         // modify original map
//         map.put("b", 20);
//         map.put("c", 30);
//         // outside view (toKey exclusive)
//         map.put("d", 40);
//         assertEquals(Integer.valueOf(20), sub.get("b"));
//         assertEquals(Integer.valueOf(30), sub.get("c"));
//         assertFalse(sub.containsKey("d"));
//         // modify via the sub‑map
//         sub.put("b", 200);
//         sub.remove("c");
//         assertEquals(Integer.valueOf(200), map.get("b"));
//         assertNull(map.get("c"));
//         // key "c" still exists in the underlying map but is removed from the view
//         assertTrue(map.containsKey("c"));
//     }

//     @ParameterizedTest(name = "subMap({0}, {1}) → expected entries {2}")
//     @MethodSource("validRangeProvider")
//     void testValidSubMapRanges(String fromKey, String toKey, Map<String, Integer> expected) {
//         ConcurrentNavigableMapNullSafe<String, Integer> testMap = expected.containsKey("e") ? mapWithE() : map;
//         ConcurrentNavigableMap<String, Integer> sub = testMap.subMap(fromKey, toKey);
//         assertEquals(expected.size(), sub.size(), () -> "Unexpected size for subMap(" + fromKey + ", " + toKey + ")");
//         assertEquals(expected, sub);
//     }

    @ParameterizedTest(name = "subMap({0}, {1}) should throw IllegalArgumentException")
    @MethodSource("invalidRangeProvider")
    void testInvalidSubMapRangesThrows(String fromKey, String toKey) {
        assertThrows(IllegalArgumentException.class, () -> map.subMap(fromKey, toKey), () -> "Expected IllegalArgumentException for subMap(" + fromKey + ", " + toKey + ")");
    }

//     @ParameterizedTest(name = "subMap({0}, {1}) with non‑existent keys")
//     @MethodSource("nonExistentKeysProvider")
//     void testNonExistentKeys(String fromKey, String toKey, Map<String, Integer> expected) {
//         ConcurrentNavigableMapNullSafe<String, Integer> testMap = mapWithE();
//         ConcurrentNavigableMap<String, Integer> sub = testMap.subMap(fromKey, toKey);
//         assertEquals(expected, sub);
//     }

//     @Test
//     void testFromKeyNotPresentButWithinRange() {
//         ConcurrentNavigableMap<String, Integer> sub = map.subMap("bb", "d");
//         Map<String, Integer> expected = Map.of("c", 3);
//         assertEquals(expected, sub);
//     }

//     @Test
//     void testBothBoundsNullProducesEmptyMap() {
//         ConcurrentNavigableMap<String, Integer> sub = map.subMap(null, null);
//         assertTrue(sub.isEmpty(), "subMap(null, null) must be empty");
//     }

//     @Test
//     void testSubMapOnEmptyMap() {
//         ConcurrentNavigableMapNullSafe<String, Integer> emptyMap = new ConcurrentNavigableMapNullSafe<>();
//         ConcurrentNavigableMap<String, Integer> sub = emptyMap.subMap("a", "c");
//         assertTrue(sub.isEmpty(), "subMap on an empty map should be empty");
//     }

//     @Test
//     void testSubMapFromNullOnEmptyMap() {
//         ConcurrentNavigableMapNullSafe<String, Integer> emptyMap = new ConcurrentNavigableMapNullSafe<>();
//         ConcurrentNavigableMap<String, Integer> sub = emptyMap.subMap(null, "c");
//         assertTrue(sub.isEmpty(), "subMap(null, ...) on an empty map should be empty");
//     }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Test
    void testSubMapClassCastExceptionFromKey() {
        ConcurrentNavigableMapNullSafe rawMap = new ConcurrentNavigableMapNullSafe();
        SAMPLE_DATA.forEach(rawMap::put);
        assertThrows(ClassCastException.class, () -> rawMap.subMap(1, "c"), "Expected ClassCastException when fromKey is an Integer");
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Test
    void testSubMapClassCastExceptionToKey() {
        ConcurrentNavigableMapNullSafe rawMap = new ConcurrentNavigableMapNullSafe();
        SAMPLE_DATA.forEach(rawMap::put);
        assertThrows(ClassCastException.class, () -> rawMap.subMap("b", new Object()), "Expected ClassCastException when toKey is a non‑Comparable Object");
    }

    @Test
    void testSubMapComparatorThrowsOnBadLowerBound() {
        Comparator<String> badComparator = (k1, k2) -> {
            if ("bad".equals(k1) || "bad".equals(k2)) {
                throw new IllegalArgumentException("bad key encountered");
            }
            return k1.compareTo(k2);
        };
        ConcurrentNavigableMapNullSafe<String, Integer> mapWithBadComp = new ConcurrentNavigableMapNullSafe<>(badComparator);
        SAMPLE_DATA.forEach(mapWithBadComp::put);
        mapWithBadComp.put("e", 5);
        assertThrows(IllegalArgumentException.class, () -> mapWithBadComp.subMap("bad", "c"), "Comparator should reject 'bad' as lower bound");
    }

    @Test
    void testSubMapComparatorThrowsOnBadUpperBound() {
        Comparator<String> badComparator = (k1, k2) -> {
            if ("bad".equals(k1) || "bad".equals(k2)) {
                throw new IllegalArgumentException("bad key encountered");
            }
            return k1.compareTo(k2);
        };
        ConcurrentNavigableMapNullSafe<String, Integer> mapWithBadComp = new ConcurrentNavigableMapNullSafe<>(badComparator);
        SAMPLE_DATA.forEach(mapWithBadComp::put);
        mapWithBadComp.put("e", 5);
        assertThrows(IllegalArgumentException.class, () -> mapWithBadComp.subMap("a", "bad"), "Comparator should reject 'bad' as upper bound");
    }

//     @SuppressWarnings("unchecked")
//     private K unmaskNullKey(Object key) {
//         return key == NULL_KEY ? null : (K) key;
//     }

    /**
     * -----------------------------------------------------------------
     *  Map interface implementation (only the operations required by the
     *  test‑suite are fully implemented; the remaining methods throw
     *  {@code UnsupportedOperationException}).
     *  -----------------------------------------------------------------
     */
//     @Override
//     public V put(K key, V value) {
//         return map.put(maskNullKey(key), value);
//     }

//     @Override
//     public V get(Object key) {
//         return map.get(maskNullKey(key));
//     }

//     @Override
//     public V remove(Object key) {
//         return map.remove(maskNullKey(key));
//     }

    @Override
    public boolean containsKey(Object key) {
        return map.containsKey(maskNullKey(key));
    }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public boolean isEmpty() {
        return map.isEmpty();
    }

//     @Override
//     public Set<K> keySet() {
//         return new AbstractSet<K>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 final Iterator<Object> it = map.keySet().iterator();
//                 return new Iterator<K>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return unmaskNullKey(it.next());
//                     }
// 
//                     @Override
//                     public void remove() {
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return map.size();
//             }
//         };
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return new AbstractSet<Entry<K, V>>() {
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 final Iterator<Entry<Object, V>> it = map.entrySet().iterator();
//                 return new Iterator<Entry<K, V>>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Entry<K, V> next() {
//                         Entry<Object, V> e = it.next();
//                         return new AbstractMap.SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
//                     }
// 
//                     @Override
//                     public void remove() {
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return map.size();
//             }
//         };
//     }

//     @Override
//     public Collection<V> values() {
//         return map.values();
//     }

    /* -----------------------------------------------------------------
     *  Sub‑map handling – this is where the original implementation
     *  failed to honour the contract concerning {@code null} bounds.
     *  ----------------------------------------------------------------- */
//     @SuppressWarnings("unchecked")
//     @Override
//     public ConcurrentNavigableMap<K, V> subMap(K fromKey, K toKey) {
//         // both bounds null → empty map
//         if (fromKey == null && toKey == null)
//             return new ConcurrentNavigableMapNullSafe<>(userComparator);
//         // lower bound null → empty map (null is the greatest key)
//         if (fromKey == null)
//             return new ConcurrentNavigableMapNullSafe<>(userComparator);
//         // upper bound null → everything after fromKey, but *excluding* the sentinel
//         if (toKey == null) {
//             ConcurrentSkipListMap<Object, V> sub = map.subMap(maskNullKey(fromKey), true, NULL_KEY, false);
//             return new ConcurrentNavigableMapNullSafe<>(sub, userComparator);
//         }
//         // normal case – inclusive lower, exclusive upper
//         ConcurrentSkipListMap<Object, V> sub = map.subMap(maskNullKey(fromKey), true, maskNullKey(toKey), false);
//         return new ConcurrentNavigableMapNullSafe<>(sub, userComparator);
//     }

    /* -----------------------------------------------------------------
     *  The remaining NavigableMap methods are not needed for the current
     *  test‑suite.  They are implemented by delegating to the underlying
     *  map where possible, otherwise they throw
     *  {@code UnsupportedOperationException}.
     *  ----------------------------------------------------------------- */
//     @Override
//     public K lowerKey(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public K floorKey(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public K ceilingKey(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public K higherKey(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Entry<K, V> lowerEntry(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Entry<K, V> firstEntry() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Entry<K, V> lastEntry() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Entry<K, V> pollFirstEntry() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Entry<K, V> pollLastEntry() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> headMap(K toKey) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> tailMap(K fromKey) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public SortedMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Comparator<? super K> comparator() {
//         return userComparator;
//     }

//     @Override
//     public K firstKey() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public K lastKey() {
//         throw new UnsupportedOperationException();
//     }

    @Override
    public boolean containsValue(Object value) {
        return map.containsValue(value);
    }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
//     }
}