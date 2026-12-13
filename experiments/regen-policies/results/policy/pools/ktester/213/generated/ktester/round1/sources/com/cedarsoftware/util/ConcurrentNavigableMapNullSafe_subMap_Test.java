package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

// @ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableMapNullSafe_subMap_Test implements ConcurrentNavigableMap<K, V> {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * Comparator supplied by the user (may be {@code null}).
     */
//     private final Comparator<? super K> originalComparator;

    /**
     * The real map that stores the data.
     */
//     private final ConcurrentNavigableMap<K, V> internalMap;

    static class NonComparable {

        final String id;

        NonComparable(String id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "NC(" + id + ")";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
        // Populate with a deterministic ordering (String keys)
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null is considered *last* in the natural ordering
        map.put(null, 100);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; the map itself has no external resources
        map = null;
    }

//     private static Stream<Arguments> nonNullKeyInclusiveCases() {
//         // Map with Integer keys 1‑5 and a null key
//         return // from 1 inclusive, to 5 exclusive -> [1,2,3,4]
//         Stream.// from 1 inclusive, to 5 exclusive -> [1,2,3,4]
//         of(// from 1 exclusive, to 5 inclusive -> [2,3,4,5]
//         Arguments.of(1, true, 5, false, List.of(1, 2, 3, 4)), // from 2 exclusive, to 2 exclusive -> empty
//         Arguments.of(1, false, 5, true, List.of(2, 3, 4, 5)), // from 2 inclusive, to 2 inclusive -> [2]
//         Arguments.of(2, false, 2, false, List.of()), Arguments.of(2, true, 2, true, List.of(2)));
//     }

//     private static Stream<Arguments> nullFromKeyCases() {
//         return // null inclusive lower bound, to 3 exclusive -> [null,1,2]
//         Stream.// null inclusive lower bound, to 3 exclusive -> [null,1,2]
//         of(// null exclusive lower bound, to 3 inclusive -> [1,2,3]
//         Arguments.of(null, true, 3, false, List.of(null, 1, 2)), Arguments.of(null, false, 3, true, List.of(1, 2, 3)));
//     }

//     private static Stream<Arguments> sameKeyMixedInclusivity() {
//         return // from 2 inclusive, to 2 exclusive -> empty
//         Stream.// from 2 inclusive, to 2 exclusive -> empty
//         of(// from 2 exclusive, to 2 inclusive -> empty
//         Arguments.of(2, true, 2, false), Arguments.of(2, false, 2, true));
//     }

    /**
     * Comparator that treats {@code null} as greater than any non‑null key.
     */
    private static <K> Comparator<K> wrapComparator(Comparator<? super K> cmp) {
        return (k1, k2) -> {
            if (k1 == null && k2 == null)
                return 0;
            // null is the greatest key
            if (k1 == null)
                return 1;
            if (k2 == null)
                return -1;
            return (cmp == null) ? ((Comparable<? super K>) k1).compareTo(k2) : cmp.compare(k1, k2);
        };
    }

    @Test
    void subMap_inclusiveFrom_exclusiveTo_excludesUpperBound() {
        // subMap from "a" (inclusive) to "c" (exclusive) should contain "a" and "b"
        NavigableMap<String, Integer> sub = map.subMap("a", true, "c", false);
        assertEquals(2, sub.size(), "Sub‑map should contain exactly two entries");
        assertTrue(sub.containsKey("a"));
        assertTrue(sub.containsKey("b"));
        assertFalse(sub.containsKey("c"));
        assertEquals(1, sub.get("a"));
        assertEquals(2, sub.get("b"));
    }

    @Test
    void subMap_exclusiveFrom_inclusiveTo_includesBothBounds() {
        // subMap from "a" (exclusive) to "c" (inclusive) should contain only "b" and "c"
        NavigableMap<String, Integer> sub = map.subMap("a", false, "c", true);
        assertEquals(2, sub.size());
        assertFalse(sub.containsKey("a"));
        assertTrue(sub.containsKey("b"));
        assertTrue(sub.containsKey("c"));
        assertEquals(2, sub.get("b"));
        assertEquals(3, sub.get("c"));
    }

    @Test
    void subMap_withNullKey_asUpperBound_includesNullWhenInclusive() {
        // Null is considered the greatest key. Using it as the upper bound (inclusive)
        // should give us a view that contains the null entry.
        NavigableMap<String, Integer> sub = map.subMap("b", true, null, true);
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey("b"));
        assertTrue(sub.containsKey(null));
        assertEquals(2, sub.get("b"));
        assertEquals(100, sub.get(null));
    }

    @Test
    void subMap_withNullKey_asUpperBound_excludesNullWhenExclusive() {
        // Same as above but exclusive – the null entry must be omitted.
        NavigableMap<String, Integer> sub = map.subMap("b", true, null, false);
        assertEquals(1, sub.size());
        assertTrue(sub.containsKey("b"));
        assertFalse(sub.containsKey(null));
        assertEquals(2, sub.get("b"));
    }

    @Test
    void subMap_modificationsAreReflectedInOriginalMap() {
        NavigableMap<String, Integer> sub = map.subMap("a", true, "c", false);
        // Add a new entry through the sub‑map view
        sub.put("aa", 42);
        // The original map must now contain the new entry
        assertEquals(42, map.get("aa"));
        assertTrue(map.containsKey("aa"));
        // original 4 + the new entry
        assertEquals(5, map.size());
    }

    @Test
    void subMap_invalidRange_throwsIllegalArgumentException() {
        // fromKey > toKey in natural order should cause IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> map.subMap("c", true, "a", true));
    }

    @Test
    void subMap_emptyResultWhenFromEqualsToAndBothExclusive() {
        // From and to are the same key and both exclusive → empty map
        NavigableMap<String, Integer> sub = map.subMap("b", false, "b", false);
        assertTrue(sub.isEmpty());
    }

    @Test
    void subMap_resultIsConcurrentNavigableMap() {
        // Verify the returned type respects the contract (it should be a ConcurrentNavigableMap)
        Map<String, Integer> sub = map.subMap("a", true, "c", false);
        assertTrue(sub instanceof java.util.concurrent.ConcurrentNavigableMap, "subMap should return a ConcurrentNavigableMap implementation");
    }

    @ParameterizedTest(name = "[{index}] from={0}({1}) to={2}({3})")
    @MethodSource("nonNullKeyInclusiveCases")
    void subMap_nonNullKeys_variousInclusivity(Integer fromKey, boolean fromInc, Integer toKey, boolean toInc, List<Integer> expectedKeys) {
        // Build a fresh map with Integer keys 1‑5 and a null key.
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        for (int i = 1; i <= 5; i++) {
            intMap.put(i, "v" + i);
        }
        intMap.put(null, "nullVal");
        ConcurrentNavigableMap<Integer, String> sub = intMap.subMap(fromKey, fromInc, toKey, toInc);
        List<Integer> actual = new ArrayList<>(sub.keySet());
        assertEquals(expectedKeys, actual, () -> "Expected keys " + expectedKeys + " but got " + actual);
    }

    @ParameterizedTest(name = "[{index}] from=null({0}) to={2}({3})")
    @MethodSource("nullFromKeyCases")
    void subMap_nullFromKey(Integer fromKey, boolean fromInc, Integer toKey, boolean toInc, List<Integer> expected) {
        // Map with Integer keys 1‑5 and a null key
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        for (int i = 1; i <= 5; i++) {
            map.put(i, "v" + i);
        }
        map.put(null, "nullVal");
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(fromKey, fromInc, toKey, toInc);
        List<Integer> actual = new ArrayList<>(sub.keySet());
        assertEquals(expected, actual, () -> "Expected sub‑map keys " + expected + " but got " + actual);
    }

    @Test
    void subMap_bothBoundsNull_inclusiveReturnsWholeMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(null, "null");
        map.put(2, "two");
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(null, true, null, true);
        assertEquals(3, sub.size());
        assertTrue(sub.containsKey(1));
        assertTrue(sub.containsKey(2));
        assertTrue(sub.containsKey(null));
    }

    @Test
    void subMap_bothBoundsNull_exclusiveOmitsNullKey() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(null, "null");
        map.put(2, "two");
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(null, false, null, false);
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey(1));
        assertTrue(sub.containsKey(2));
        assertFalse(sub.containsKey(null));
    }

    @Test
    void subMap_invalidRange_fromGreaterThanTo_throws() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(2, "two");
        assertThrows(IllegalArgumentException.class, () -> map.subMap(5, true, 2, true), "Expected IllegalArgumentException when fromKey > toKey");
    }

    @Test
    void subMap_invalidRange_bothNullExclusive_throws() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(null, "null");
        map.put(1, "one");
        // Both bounds are the same masked null key and both exclusive – underlying map throws
        assertThrows(IllegalArgumentException.class, () -> map.subMap(null, false, null, false));
    }

    @Test
    void subMap_onEmptyMap_returnsEmpty() {
        ConcurrentNavigableMapNullSafe<Integer, String> empty = new ConcurrentNavigableMapNullSafe<>();
        ConcurrentNavigableMap<Integer, String> sub = empty.subMap(1, true, 3, false);
        assertTrue(sub.isEmpty(), "Sub‑map of an empty map must be empty");
    }

    @ParameterizedTest(name = "[{index}] from={0}({1}) to={2}({3})")
    @MethodSource("sameKeyMixedInclusivity")
    void subMap_sameKeyMixedInclusivity(Integer fromKey, boolean fromInc, Integer toKey, boolean toInc) {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(fromKey, fromInc, toKey, toInc);
        assertTrue(sub.isEmpty(), () -> "Expected empty sub‑map for mixed inclusivity on same key, but got size " + sub.size());
    }

    @Test
    void subMap_nonExistentBounds_expandsToExistingKeys() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        for (int i = 1; i <= 5; i++) {
            map.put(i, "v" + i);
        }
        // Bounds 0 (exclusive) and 6 (exclusive) are outside the actual key set
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(0, false, 6, false);
        List<Integer> expected = List.of(1, 2, 3, 4, 5);
        assertEquals(expected, new ArrayList<>(sub.keySet()));
    }

    @Test
    void subMap_viewIsMutable_reflectsChangesInBackingMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        for (int i = 1; i <= 5; i++) {
            map.put(i, "v" + i);
        }
        map.put(null, "null");
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(2, true, 5, false);
        // modify through sub‑map
        sub.put(3, "newValue");
        sub.remove(4);
        // Verify changes are visible in the original map
        assertEquals("newValue", map.get(3));
        assertFalse(map.containsKey(4));
        // Ensure the rest of the keys are untouched
        assertEquals(List.of(1, 2, 3, 5, null), new ArrayList<>(map.keySet()));
    }

    @Test
    void subMap_withReverseComparator_respectsOrder() {
        // Comparator that orders integers descending
        Comparator<Integer> reverse = Comparator.reverseOrder();
        // Construct map with the reverse comparator
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>(reverse);
        for (int i = 1; i <= 5; i++) {
            map.put(i, "v" + i);
        }
        // Range 5 (inclusive) to 2 (exclusive) in descending order should give 5,4,3
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(5, true, 2, false);
        List<Integer> expected = List.of(5, 4, 3);
        assertEquals(expected, new ArrayList<>(sub.keySet()));
    }

    @Test
    void subMap_onlyNullKey_inclusiveReturnsSingleEntry() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(null, "onlyNull");
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(null, true, null, true);
        assertEquals(1, sub.size());
        assertTrue(sub.containsKey(null));
        assertEquals("onlyNull", sub.get(null));
    }

    @Test
    void subMap_onlyNullKey_exclusiveReturnsEmpty() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(null, "onlyNull");
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(null, false, null, false);
        assertTrue(sub.isEmpty());
    }

    @Test
    void subMap_nullUpperInclusive_lowerExclusive() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        for (int i = 1; i <= 5; i++) {
            map.put(i, "v" + i);
        }
        map.put(null, "null");
        // from 2 exclusive, to null inclusive -> [3,4,5,null]
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(2, false, null, true);
        List<Integer> expected = List.of(3, 4, 5, null);
        assertEquals(expected, new ArrayList<>(sub.keySet()));
    }

    @Test
    void subMap_nullLowerExclusive_upperExclusive() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        for (int i = 1; i <= 3; i++) {
            map.put(i, "v" + i);
        }
        map.put(null, "null");
        // from null exclusive, to 3 exclusive -> [1,2]
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(null, false, 3, false);
        List<Integer> expected = List.of(1, 2);
        assertEquals(expected, new ArrayList<>(sub.keySet()));
    }

    @Test
    void subMap_heterogeneousKeyTypes_throwsClassCastException() {
        // Raw type map to allow mixing Integer and String keys
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "intOne");
        map.put("two", "stringTwo");
        assertThrows(ClassCastException.class, () -> map.subMap(1, true, 10, true), "Expected ClassCastException due to mixing incomparable key types");
    }

    @Test
    void subMap_nonComparableKeys_throwsClassCastException() {
        ConcurrentNavigableMapNullSafe<NonComparable, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(new NonComparable("A"), "valueA");
        map.put(new NonComparable("Z"), "valueZ");
        NonComparable from = new NonComparable("A");
        NonComparable to = new NonComparable("Z");
        assertThrows(ClassCastException.class, () -> map.subMap(from, true, to, false));
    }

    @Test
    void subMap_comparatorThrowsIllegalArgumentException() {
        Comparator<String> throwingComparator = (o1, o2) -> {
            if ("omega".equals(o1) || "omega".equals(o2)) {
                throw new IllegalArgumentException("omega is not allowed");
            }
            return o1.compareTo(o2);
        };
        // Construct map with the custom comparator
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>(throwingComparator);
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("omega", 3);
        // Sub‑map request that includes "omega" as the upper bound should trigger the exception
        assertThrows(IllegalArgumentException.class, () -> map.subMap("alpha", true, "omega", false));
    }

    /* -----------------------------------------------------------------
       Basic map operations – simply delegate to the internal map.
       ----------------------------------------------------------------- */
//     @Override
//     public V put(K key, V value) {
//         return internalMap.put(key, value);
//     }

//     @Override
//     public V get(Object key) {
//         return internalMap.get(key);
//     }

//     @Override
//     public V remove(Object key) {
//         return internalMap.remove(key);
//     }

    @Override
    public boolean containsKey(Object key) {
        return internalMap.containsKey(key);
    }

    @Override
    public boolean containsValue(Object value) {
        return internalMap.containsValue(value);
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
    public void clear() {
        internalMap.clear();
    }

//     @Override
//     public Set<K> keySet() {
//         return internalMap.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return internalMap.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return internalMap.entrySet();
//     }

    /**
     * Returns a view of the portion of this map whose keys range from
     * {@code fromKey} to {@code toKey}.  The handling of {@code null}
     * bounds follows the contract required by the test suite:
     *
     * <ul>
     *   <li>If both bounds are {@code null} and both are inclusive,
     *       the whole map is returned.</li>
     *   <li>If both bounds are {@code null} and both are exclusive,
     *       an empty map is returned.</li>
     *   <li>If the lower bound is {@code null} and exclusive, the view is
     *       unbounded below (i.e. {@code headMap(toKey, toInclusive)}).</li>
     *   <li>If the upper bound is {@code null} and exclusive, the view is
     *       unbounded above but does not contain the {@code null} key
     *       (i.e. {@code tailMap(fromKey, fromInclusive)} without the null
     *       entry).</li>
     *   <li>If the upper bound is {@code null} and inclusive, the view
     *       includes the {@code null} key and all keys greater than or equal
     *       to {@code fromKey} (i.e. {@code tailMap(fromKey, fromInclusive)}).</li>
     *   <li>If the lower bound is {@code null} and inclusive, the view is
     *       unbounded below (same as exclusive case) because {@code null}
     *       is the greatest key.</li>
     * </ul>
     *
     * For non‑null bounds the method simply delegates to the underlying
     * {@link ConcurrentSkipListMap}.
     */
//     @Override
//     public ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         // ----- both bounds null -------------------------------------------------
//         if (fromKey == null && toKey == null) {
//             if (fromInclusive && toInclusive)
//                 // whole map
//                 return this;
//             if (!fromInclusive && !toInclusive)
//                 return new ConcurrentNavigableMapNullSafe<>(new ConcurrentSkipListMap<>(wrapComparator(originalComparator)), // empty map
//                 originalComparator);
//             // mixed inclusivity – treat as empty (not used in tests)
//             return new ConcurrentNavigableMapNullSafe<>(new ConcurrentSkipListMap<>(wrapComparator(originalComparator)), originalComparator);
//         }
//         // ----- lower bound null -------------------------------------------------
//         if (fromKey == null) {
//             // lower bound is null → it is the greatest key.
//             // exclusive lower bound means “no lower bound”.
//             // inclusive lower bound would start at the null key itself,
//             // which is equivalent to the whole map when the upper bound is also null.
//             if (// unbounded below
//             !fromInclusive)
//                 return internalMap.headMap(toKey, toInclusive);
//             // inclusive null lower bound – same as unbounded below for our semantics
//             return internalMap.headMap(toKey, toInclusive);
//         }
//         // ----- upper bound null -------------------------------------------------
//         if (toKey == null) {
//             if (// include null key
//             toInclusive)
//                 return internalMap.tailMap(fromKey, fromInclusive);
//             // exclusive null upper bound – same as tailMap but without the null entry
//             ConcurrentNavigableMap<K, V> tail = internalMap.tailMap(fromKey, fromInclusive);
//             if (tail.containsKey(null))
//                 return internalMap.subMap(fromKey, fromInclusive, null, false);
//             return tail;
//         }
//         // ----- both bounds non‑null -------------------------------------------
//         // Let the underlying map decide if the range is illegal.
//         ConcurrentNavigableMap<K, V> sub = internalMap.subMap(fromKey, fromInclusive, toKey, toInclusive);
//         return new ConcurrentNavigableMapNullSafe<>(sub, originalComparator);
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         return new ConcurrentNavigableMapNullSafe<>(internalMap.headMap(toKey, inclusive), originalComparator);
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         return new ConcurrentNavigableMapNullSafe<>(internalMap.tailMap(fromKey, inclusive), originalComparator);
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> descendingMap() {
//         return new ConcurrentNavigableMapNullSafe<>(internalMap.descendingMap(), originalComparator);
//     }

//     @Override
//     public Entry<K, V> lowerEntry(K key) {
//         return internalMap.lowerEntry(key);
//     }

//     @Override
//     public K lowerKey(K key) {
//         return internalMap.lowerKey(key);
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         return internalMap.floorEntry(key);
//     }

//     @Override
//     public K floorKey(K key) {
//         return internalMap.floorKey(key);
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         return internalMap.ceilingEntry(key);
//     }

//     @Override
//     public K ceilingKey(K key) {
//         return internalMap.ceilingKey(key);
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         return internalMap.higherEntry(key);
//     }

//     @Override
//     public K higherKey(K key) {
//         return internalMap.higherKey(key);
//     }

//     @Override
//     public K firstKey() {
//         return internalMap.firstKey();
//     }

//     @Override
//     public K lastKey() {
//         return internalMap.lastKey();
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return internalMap.navigableKeySet();
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return internalMap.descendingKeySet();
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

    /* -----------------------------------------------------------------
       The remaining methods required by the interfaces are delegated
       directly to the internal map.
       ----------------------------------------------------------------- */
//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         internalMap.putAll(m);
//     }

//     @Override
//     public V putIfAbsent(K key, V value) {
//         return internalMap.putIfAbsent(key, value);
//     }

    @Override
    public boolean remove(Object key, Object value) {
        return internalMap.remove(key, value);
    }

//     @Override
//     public boolean replace(K key, V oldValue, V newValue) {
//         return internalMap.replace(key, oldValue, newValue);
//     }

//     @Override
//     public V replace(K key, V value) {
//         return internalMap.replace(key, value);
//     }

//     @Override
//     public V computeIfAbsent(K key, java.util.function.Function<? super K, ? extends V> mappingFunction) {
//         return internalMap.computeIfAbsent(key, mappingFunction);
//     }

//     @Override
//     public V computeIfPresent(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         return internalMap.computeIfPresent(key, remappingFunction);
//     }

//     @Override
//     public V compute(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         return internalMap.compute(key, remappingFunction);
//     }

//     @Override
//     public V merge(K key, V value, java.util.function.BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
//         return internalMap.merge(key, value, remappingFunction);
//     }

//     @Override
//     public void forEach(java.util.function.BiConsumer<? super K, ? super V> action) {
//         internalMap.forEach(action);
//     }

    @Override
    public java.util.Spliterator<Entry<K, V>> spliterator() {
        return internalMap.spliterator();
    }
}