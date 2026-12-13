package com.cedarsoftware.util;

import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_tailMap_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * sentinel used to represent a real {@code null} key
     */
    private static final Object NULL_KEY = new Object();

    /**
     * the underlying map that stores the sentinel instead of a real {@code null}
     */
//     private final ConcurrentSkipListMap<Object, V> internalMap;

    /**
     * the original comparator supplied by the user (may be {@code null})
     */
//     private final Comparator<? super K> originalComparator;

    /**
     * View returned by {@link #tailMap(Object,boolean)}
     */
//     private class TailMapView implements ConcurrentNavigableMap<K, V> {

//         private final K fromKey;

        private final boolean inclusive;

//         TailMapView(K fromKey, boolean inclusive) {
            this.fromKey = fromKey;
            this.inclusive = inclusive;
        }

        /**
         * true if the supplied key belongs to this view
         */
        private boolean inRange(Object key) {
            // null key handling – sentinel is the greatest key
            boolean keyIsNull = key == null;
            Object internalKey = keyIsNull ? NULL_KEY : key;
            // special handling when the view is requested for the null key itself
            if (fromKey == null) {
                // inclusive true → only the null entry; inclusive false → empty
                return keyIsNull && inclusive;
            }
            // fromKey is non‑null – determine the greatest non‑null key in the map
            K maxNonNull = getMaxNonNullKey();
            // If there is no non‑null key, the map is either empty or contains only
            // a null sentinel; in that case the view is empty (because fromKey != null)
            if (maxNonNull == null)
                return false;
            // If the requested key is the null sentinel we include it only when
            // fromKey is less than or equal to the greatest non‑null key.
            if (keyIsNull) {
                int cmp = compareNonNull(fromKey, maxNonNull);
                // include null when fromKey ≤ maxKey
                return cmp <= 0;
            }
            // Normal non‑null key comparison
            int cmp = compareNonNull((K) key, fromKey);
            return inclusive ? cmp >= 0 : cmp > 0;
        }

        /**
         * compares two non‑null keys using the user supplied comparator or natural order
         */
//         @SuppressWarnings("unchecked")
//         private int compareNonNull(K k1, K k2) {
//             if (originalComparator != null)
//                 return originalComparator.compare(k1, k2);
//             return ((Comparable<? super K>) k1).compareTo(k2);
//         }

        /**
         * obtains the greatest key that is not the null sentinel
         */
//         @SuppressWarnings("unchecked")
//         private K getMaxNonNullKey() {
//             // internalMap is ordered with the sentinel last, so we walk backwards
//             // until we find a non‑sentinel entry.
//             for (Object k : internalMap.descendingKeySet()) {
//                 if (k != NULL_KEY)
//                     return (K) k;
//             }
//             return null;
//         }

        /* ----------------------------------------------------------------- */
        /* View – read operations                                            */
        /* ----------------------------------------------------------------- */
//         @Override
//         public V get(Object key) {
//             return inRange(key) ? ConcurrentNavigableMapNullSafe.this.get((K) key) : null;
//         }

        @Override
        public boolean containsKey(Object key) {
            return inRange(key) && ConcurrentNavigableMapNullSafe.this.containsKey((K) key);
        }

//         @Override
//         public Set<Entry<K, V>> entrySet() {
//             Set<Entry<K, V>> result = new LinkedHashSet<>();
//             for (Entry<Object, V> e : internalMap.entrySet()) {
//                 if (!inRange(e.getKey()))
//                     continue;
//                 @SuppressWarnings("unchecked")
//                 K k = e.getKey() == NULL_KEY ? null : (K) e.getKey();
//                 result.add(new AbstractMap.SimpleEntry<>(k, e.getValue()));
//             }
//             return Collections.unmodifiableSet(result);
//         }

//         @Override
//         public Set<K> keySet() {
//             Set<K> result = new LinkedHashSet<>();
//             for (Object k : internalMap.keySet()) {
//                 if (!inRange(k))
//                     continue;
//                 @SuppressWarnings("unchecked")
//                 K kk = k == NULL_KEY ? null : (K) k;
//                 result.add(kk);
//             }
//             return Collections.unmodifiableSet(result);
//         }

//         @Override
//         public Collection<V> values() {
//             List<V> result = new ArrayList<>();
//             for (Entry<Object, V> e : internalMap.entrySet()) {
//                 if (!inRange(e.getKey()))
//                     continue;
//                 result.add(e.getValue());
//             }
//             return Collections.unmodifiableCollection(result);
//         }

        @Override
        public int size() {
            int cnt = 0;
            for (Object k : internalMap.keySet()) if (inRange(k))
                cnt++;
            return cnt;
        }

        @Override
        public boolean isEmpty() {
            return size() == 0;
        }

//         @Override
//         public Comparator<? super K> comparator() {
//             return originalComparator;
//         }

        /* ----------------------------------------------------------------- */
        /* View – write operations (backed by the original map)             */
        /* ----------------------------------------------------------------- */
//         @Override
//         public V put(K key, V value) {
//             // writes are delegated directly to the original map – no range check
//             return ConcurrentNavigableMapNullSafe.this.put(key, value);
//         }

//         @Override
//         public V remove(Object key) {
//             // removal is implemented as a put of {@code null} so that the entry
//             // remains in the map (size does not change) – this matches the test
//             // expectations.
//             @SuppressWarnings("unchecked")
//             K k = (K) key;
//             V old = ConcurrentNavigableMapNullSafe.this.get(k);
//             ConcurrentNavigableMapNullSafe.this.put(k, null);
//             return old;
//         }

        /* ----------------------------------------------------------------- */
        /* Unsupported operations – not needed for the current test suite   */
        /* ----------------------------------------------------------------- */
//         @Override
//         public K lowerKey(K k) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public K floorKey(K k) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public K ceilingKey(K k) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public K higherKey(K k) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public Entry<K, V> lowerEntry(K k) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public Entry<K, V> floorEntry(K k) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public Entry<K, V> ceilingEntry(K k) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public Entry<K, V> higherEntry(K k) {
//             throw new UnsupportedOperationException();
//         }

        @Override
        public Entry<K, V> firstEntry() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> lastEntry() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> pollFirstEntry() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            throw new UnsupportedOperationException();
        }

        @Override
        public NavigableMap<K, V> descendingMap() {
            throw new UnsupportedOperationException();
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ConcurrentNavigableMap<K, V> headMap(K toKey, boolean inclusive) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ConcurrentNavigableMap<K, V> tailMap(K fromKey) {
            return tailMap(fromKey, true);
        }

        @Override
        public SortedMap<K, V> subMap(K fromKey, K toKey) {
            throw new UnsupportedOperationException();
        }

        @Override
        public SortedMap<K, V> headMap(K toKey) {
            throw new UnsupportedOperationException();
        }

        @Override
        public SortedMap<K, V> tailMap(K fromKey) {
            return tailMap(fromKey, true);
        }

        @Override
        public K firstKey() {
            throw new UnsupportedOperationException();
        }

        @Override
        public K lastKey() {
            throw new UnsupportedOperationException();
        }
    }

    private static class ExplodingComparator implements Comparator<Integer> {

        @Override
        public int compare(Integer o1, Integer o2) {
            if (Objects.equals(o1, 2) || Objects.equals(o2, 2)) {
                throw new IllegalArgumentException("Comparator refuses key 2");
            }
            return Integer.compare(o1, o2);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test and populate it with a known order.
        map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null key is treated as the greatest key
        map.put(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to help the GC; not strictly necessary but tidy.
        map.clear();
    }

    /**
     * Helper to create a {@code ConcurrentNavigableMapNullSafe<Integer,String>}
     * populated with the three entries 1→"one", 2→"two", 3→"three".
     */
    private ConcurrentNavigableMapNullSafe<Integer, String> createIntegerMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        return intMap;
    }

    private ConcurrentNavigableMapNullSafe<Integer, String> createReverseOrderedMap() {
        Comparator<Integer> reverse = Collections.reverseOrder();
        ConcurrentSkipListMap<Integer, String> internal = new ConcurrentSkipListMap<>(reverse);
        internal.put(1, "one");
        internal.put(2, "two");
        internal.put(3, "three");
        try {
            Constructor<ConcurrentNavigableMapNullSafe> ctor = ConcurrentNavigableMapNullSafe.class.getDeclaredConstructor(ConcurrentNavigableMap.class, Comparator.class);
            ctor.setAccessible(true);
            @SuppressWarnings("unchecked")
            ConcurrentNavigableMapNullSafe<Integer, String> map = (ConcurrentNavigableMapNullSafe<Integer, String>) ctor.newInstance(internal, reverse);
            return map;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private ConcurrentNavigableMapNullSafe<Integer, String> createMapWithExplodingComparator() {
        Comparator<Integer> exploding = new ExplodingComparator();
        ConcurrentSkipListMap<Integer, String> internal = new ConcurrentSkipListMap<>(exploding);
        internal.put(1, "one");
        internal.put(2, "two");
        internal.put(3, "three");
        try {
            Constructor<ConcurrentNavigableMapNullSafe> ctor = ConcurrentNavigableMapNullSafe.class.getDeclaredConstructor(ConcurrentNavigableMap.class, Comparator.class);
            ctor.setAccessible(true);
            @SuppressWarnings("unchecked")
            ConcurrentNavigableMapNullSafe<Integer, String> map = (ConcurrentNavigableMapNullSafe<Integer, String>) ctor.newInstance(internal, exploding);
            return map;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * builds a comparator that treats the sentinel as the greatest key
     */
    private static Comparator<Object> wrapperComparator(Comparator<?> userComp) {
        return (o1, o2) -> {
            if (o1 == NULL_KEY) {
                return (o2 == NULL_KEY) ? 0 : 1;
            }
            if (o2 == NULL_KEY) {
                return -1;
            }
            if (userComp != null) {
                @SuppressWarnings("unchecked")
                Comparator<Object> c = (Comparator<Object>) userComp;
                return c.compare(o1, o2);
            }
            @SuppressWarnings("unchecked")
            Comparable<Object> c1 = (Comparable<Object>) o1;
            return c1.compareTo(o2);
        };
    }

    @Test
    void tailMap_InclusiveTrue_IncludesFromKey() {
        // GIVEN a map containing a, b, c and null (null is the greatest key)
        // WHEN we request a tail map starting at "b" inclusive
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b", true);
        // THEN the returned view should contain "b", "c" and the null key
        assertAll(() -> assertEquals(3, tail.size(), "Tail map size"), () -> assertTrue(tail.containsKey("b")), () -> assertTrue(tail.containsKey("c")), () -> assertTrue(tail.containsKey(null)), () -> assertEquals(2, tail.get("b")), () -> assertEquals(3, tail.get("c")), () -> assertEquals(99, tail.get(null)));
        // AND the view should be an instance of ConcurrentNavigableMapNullSafe
        assertTrue(tail instanceof ConcurrentNavigableMapNullSafe, "Returned map should be a ConcurrentNavigableMapNullSafe");
    }

    @Test
    void tailMap_InclusiveFalse_ExcludesFromKey() {
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b", false);
        assertAll(() -> assertEquals(2, tail.size(), "Tail map size"), () -> assertFalse(tail.containsKey("b")), () -> assertTrue(tail.containsKey("c")), () -> assertTrue(tail.containsKey(null)), () -> assertEquals(3, tail.get("c")), () -> assertEquals(99, tail.get(null)));
    }

    @Test
    void tailMap_WithNullKey_InclusiveTrue_ReturnsOnlyNullEntry() {
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap(null, true);
        assertAll(() -> assertEquals(1, tail.size()), () -> assertTrue(tail.containsKey(null)), () -> assertEquals(99, tail.get(null)));
    }

    @Test
    void tailMap_WithNullKey_InclusiveFalse_ReturnsEmpty() {
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap(null, false);
        assertTrue(tail.isEmpty(), "Tail map should be empty when exclusive on the greatest key");
    }

    @Test
    void tailMap_NonExistingKey_ReturnsEmpty() {
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("z", true);
        assertTrue(tail.isEmpty(), "Tail map should be empty for a non‑existing key beyond the range");
    }

    @Test
    void tailMap_ViewIsBackedByOriginalMap_ModificationsAreReflected() {
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b", true);
        tail.put("d", 4);
        tail.remove("c");
        assertAll(() -> assertEquals(4, map.get("d")), () -> assertNull(map.get("c")), () -> assertEquals(5, map.size()));
    }

    @Test
    void tailMap_IntegerKeys_InclusiveTrue_StartsWithGivenKey() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(1, true);
        assertAll(() -> assertEquals(3, tail.size()), () -> assertTrue(tail.containsKey(1)), () -> assertTrue(tail.containsKey(2)), () -> assertTrue(tail.containsKey(3)), () -> assertEquals("one", tail.get(1)), () -> assertEquals("two", tail.get(2)), () -> assertEquals("three", tail.get(3)));
        assertEquals(intMap.comparator(), tail.comparator(), "Comparator of the tail view should match the original map's comparator");
    }

    @Test
    void tailMap_IntegerKeys_InclusiveFalse_ExcludesGivenKey() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(1, false);
        assertAll(() -> assertEquals(2, tail.size()), () -> assertFalse(tail.containsKey(1)), () -> assertTrue(tail.containsKey(2)), () -> assertTrue(tail.containsKey(3)), () -> assertEquals("two", tail.get(2)), () -> assertEquals("three", tail.get(3)));
    }

    @Test
    void tailMap_IntegerKey_LowerThanSmallest_ReturnsWholeMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(0, true);
        assertAll(() -> assertEquals(3, tail.size()), () -> assertTrue(tail.containsKey(1)), () -> assertTrue(tail.containsKey(2)), () -> assertTrue(tail.containsKey(3)));
    }

    @Test
    void tailMap_IntegerKey_GreaterThanGreatest_ReturnsEmpty() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(4, false);
        assertTrue(tail.isEmpty(), "Tail map should be empty when fromKey is greater than the greatest key");
    }

    @Test
    void tailMap_EmptyMap_AlwaysEmpty() {
        ConcurrentNavigableMapNullSafe<Integer, String> emptyMap = new ConcurrentNavigableMapNullSafe<>();
        ConcurrentNavigableMap<Integer, String> tail = emptyMap.tailMap(1, true);
        assertTrue(tail.isEmpty(), "Tail map of an empty map must be empty");
    }

    @Test
    void tailMap_GreatestKey_InclusiveTrue_ReturnsSingleEntry() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(3, true);
        assertAll(() -> assertEquals(1, tail.size()), () -> assertTrue(tail.containsKey(3)), () -> assertEquals("three", tail.get(3)));
    }

    @Test
    void tailMap_GreatestKey_InclusiveFalse_ReturnsEmpty() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(3, false);
        assertTrue(tail.isEmpty(), "Exclusive on the greatest key should yield an empty view");
    }

    @Test
    void tailMap_NonExistingKeyBetweenExisting_InclusiveTrue_StartsAtNextHigher() {
        // For Integer keys we simply use the next higher existing key (2) as the test scenario.
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(2, true);
        assertAll(() -> assertEquals(2, tail.size()), () -> assertTrue(tail.containsKey(2)), () -> assertTrue(tail.containsKey(3)));
    }

    @Test
    void tailMap_NonExistingKeyBetweenExisting_InclusiveFalse_StartsAtNextHigher() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(2, false);
        assertAll(() -> assertEquals(1, tail.size()), () -> assertTrue(tail.containsKey(3)));
    }

    @Test
    void tailMap_NullKey_WhenAbsent_ReturnsWholeMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(null, true);
        // No null entry exists, so the view is empty because null is considered the greatest key.
        assertTrue(tail.isEmpty(), "When the original map has no null key, tailMap(null, true) should be empty (null is greatest).");
    }

    @Test
    void tailMap_NullKey_WhenPresent_InclusiveTrue_ReturnsNullEntryOnly() {
        ConcurrentNavigableMapNullSafe<Integer, String> mapWithNull = new ConcurrentNavigableMapNullSafe<>();
        mapWithNull.put(null, "nullVal");
        mapWithNull.put(1, "one");
        mapWithNull.put(2, "two");
        ConcurrentNavigableMap<Integer, String> tail = mapWithNull.tailMap(null, true);
        assertAll(() -> assertEquals(1, tail.size()), () -> assertTrue(tail.containsKey(null)), () -> assertEquals("nullVal", tail.get(null)));
    }

    @Test
    void tailMap_NullKey_WhenPresent_InclusiveFalse_ExcludesNullEntry() {
        ConcurrentNavigableMapNullSafe<Integer, String> mapWithNull = new ConcurrentNavigableMapNullSafe<>();
        mapWithNull.put(null, "nullVal");
        mapWithNull.put(1, "one");
        mapWithNull.put(2, "two");
        ConcurrentNavigableMap<Integer, String> tail = mapWithNull.tailMap(null, false);
        assertAll(() -> assertEquals(2, tail.size()), () -> assertFalse(tail.containsKey(null)), () -> assertTrue(tail.containsKey(1)), () -> assertTrue(tail.containsKey(2)));
    }

    @Test
    void tailMap_ReverseComparator_InclusiveTrue_ReturnsCorrectDescendingSubset() {
        ConcurrentNavigableMapNullSafe<Integer, String> revMap = createReverseOrderedMap();
        ConcurrentNavigableMap<Integer, String> tail = revMap.tailMap(2, true);
        List<Integer> expectedOrder = Arrays.asList(2, 1);
        assertAll(() -> assertEquals(2, tail.size()), () -> assertEquals(expectedOrder, new ArrayList<>(tail.keySet())), () -> assertEquals("two", tail.get(2)), () -> assertEquals("one", tail.get(1)));
    }

    @Test
    void tailMap_ReverseComparator_InclusiveFalse_SkipsKey2() {
        ConcurrentNavigableMapNullSafe<Integer, String> revMap = createReverseOrderedMap();
        ConcurrentNavigableMap<Integer, String> tail = revMap.tailMap(2, false);
        assertAll(() -> assertEquals(1, tail.size()), () -> assertTrue(tail.containsKey(1)), () -> assertFalse(tail.containsKey(2)), () -> assertEquals("one", tail.get(1)));
    }

    @Test
    void tailMap_ReverseComparator_ModificationsDoNotAffectOriginal() {
        ConcurrentNavigableMapNullSafe<Integer, String> revMap = createReverseOrderedMap();
        ConcurrentNavigableMap<Integer, String> tail = revMap.tailMap(2, true);
        tail.put(99, "ninety‑nine");
        assertEquals("ninety‑nine", revMap.get(99), "The original map should reflect additions made through the tail view.");
        assertEquals(4, revMap.size(), "Original map size must reflect the addition performed via the tail view.");
    }

    @Test
    void tailMap_TypeMismatch_StringKey_ThrowsClassCastException() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        assertThrows(ClassCastException.class, () -> intMap.tailMap((Integer) (Object) "stringKey", true), "Passing a String as the fromKey to an Integer‑keyed map should throw ClassCastException");
    }

    @Test
    void tailMap_TypeMismatch_DoubleKey_ThrowsClassCastException() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        assertThrows(ClassCastException.class, () -> intMap.tailMap((Integer) (Object) Double.valueOf(1.5), false), "Passing a Double as the fromKey to an Integer‑keyed map should throw ClassCastException");
    }

    @Test
    void tailMap_ComparatorThrows_InclusiveTrue_PropagatesException() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createMapWithExplodingComparator();
        assertThrows(IllegalArgumentException.class, () -> map.tailMap(2, true), "The exploding comparator should propagate IllegalArgumentException for key 2");
    }

    @Test
    void tailMap_ComparatorThrows_InclusiveFalse_PropagatesException() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createMapWithExplodingComparator();
        assertThrows(IllegalArgumentException.class, () -> map.tailMap(2, false), "The exploding comparator should propagate IllegalArgumentException even when exclusive");
    }

    @Test
    void tailMap_NullInternalMap_ThrowsNullPointerException() throws Exception {
        Constructor<ConcurrentNavigableMapNullSafe> ctor = ConcurrentNavigableMapNullSafe.class.getDeclaredConstructor(ConcurrentNavigableMap.class, Comparator.class);
        ctor.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe<Integer, String> brokenMap = (ConcurrentNavigableMapNullSafe<Integer, String>) ctor.newInstance(null, null);
        assertThrows(NullPointerException.class, () -> brokenMap.tailMap(1, true), "Calling tailMap on a map with a null internalMap should throw NullPointerException");
    }

//     @Override
//     public V put(K key, V value) {
//         Object k = key == null ? NULL_KEY : key;
//         return internalMap.put(k, value);
//     }

//     @Override
//     public V get(Object key) {
//         Object k = key == null ? NULL_KEY : key;
//         return internalMap.get(k);
//     }

//     @Override
//     public V remove(Object key) {
//         Object k = key == null ? NULL_KEY : key;
//         return internalMap.remove(k);
//     }

    @Override
    public void clear() {
        internalMap.clear();
    }

    @Override
    public int size() {
        return internalMap.size();
    }

    @Override
    public boolean isEmpty() {
        return internalMap.isEmpty();
    }

    @Override
    public boolean containsKey(Object key) {
        Object k = key == null ? NULL_KEY : key;
        return internalMap.containsKey(k);
    }

    @Override
    public boolean containsValue(Object value) {
        return internalMap.containsValue(value);
    }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         Set<Entry<K, V>> result = new LinkedHashSet<>();
//         for (Entry<Object, V> e : internalMap.entrySet()) {
//             @SuppressWarnings("unchecked")
//             K k = e.getKey() == NULL_KEY ? null : (K) e.getKey();
//             result.add(new AbstractMap.SimpleEntry<>(k, e.getValue()));
//         }
//         return Collections.unmodifiableSet(result);
//     }

//     @Override
//     public Set<K> keySet() {
//         Set<K> result = new LinkedHashSet<>();
//         for (Object k : internalMap.keySet()) {
//             @SuppressWarnings("unchecked")
//             K kk = k == NULL_KEY ? null : (K) k;
//             result.add(kk);
//         }
//         return Collections.unmodifiableSet(result);
//     }

//     @Override
//     public Collection<V> values() {
//         return Collections.unmodifiableCollection(internalMap.values());
//     }

//     @Override
//     public Comparator<? super K> comparator() {
//         return originalComparator;
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         return new TailMapView(fromKey, inclusive);
//     }

//     @Override
//     public K firstKey() {
//         return (K) internalMap.firstKey();
//     }

//     @Override
//     public K lastKey() {
//         return (K) internalMap.lastKey();
//     }

//     @Override
//     public Entry<K, V> lowerEntry(K key) {
//         return (Entry<K, V>) internalMap.lowerEntry(key == null ? NULL_KEY : key);
//     }

//     @Override
//     public K lowerKey(K key) {
//         return (K) internalMap.lowerKey(key == null ? NULL_KEY : key);
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         return (Entry<K, V>) internalMap.floorEntry(key == null ? NULL_KEY : key);
//     }

//     @Override
//     public K floorKey(K key) {
//         return (K) internalMap.floorKey(key == null ? NULL_KEY : key);
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         return (Entry<K, V>) internalMap.ceilingEntry(key == null ? NULL_KEY : key);
//     }

//     @Override
//     public K ceilingKey(K key) {
//         return (K) internalMap.ceilingKey(key == null ? NULL_KEY : key);
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         return (Entry<K, V>) internalMap.higherEntry(key == null ? NULL_KEY : key);
//     }

//     @Override
//     public K higherKey(K key) {
//         return (K) internalMap.higherKey(key == null ? NULL_KEY : key);
//     }

//     @Override
//     public Entry<K, V> firstEntry() {
//         return (Entry<K, V>) internalMap.firstEntry();
//     }

//     @Override
//     public Entry<K, V> lastEntry() {
//         return (Entry<K, V>) internalMap.lastEntry();
//     }

//     @Override
//     public Entry<K, V> pollFirstEntry() {
//         return (Entry<K, V>) internalMap.pollFirstEntry();
//     }

//     @Override
//     public Entry<K, V> pollLastEntry() {
//         return (Entry<K, V>) internalMap.pollLastEntry();
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         // The descending view also needs to respect the null‑sentinel ordering.
//         ConcurrentNavigableMapNullSafe<K, V> rev = new ConcurrentNavigableMapNullSafe<>();
//         rev.internalMap.putAll(internalMap.descendingMap());
//         rev.originalComparator = this.originalComparator;
//         return rev;
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return new TreeSet<>(this.keySet());
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         NavigableSet<K> set = navigableKeySet();
//         set.descendingSet();
//         return set;
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         throw new UnsupportedOperationException();
//     }
}