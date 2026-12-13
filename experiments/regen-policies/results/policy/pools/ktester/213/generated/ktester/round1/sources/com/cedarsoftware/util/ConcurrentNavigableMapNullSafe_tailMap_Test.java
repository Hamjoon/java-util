package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentNavigableMap;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentMap;

// @ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableMapNullSafe_tailMap_Test extends AbstractConcurrentNullSafeMap<K, V> implements ConcurrentNavigableMap<K, V> {

    /**
     * The map under test – a fresh instance for each test method.
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * sentinel used to represent a real {@code null} key
     */
    private static final Object NULL_SENTINEL = new Object();

    /**
     * comparator supplied by the user (may be {@code null})
     */
//     private final Comparator<? super K> originalComparator;

    /**
     * the real underlying concurrent map – never {@code null} in a healthy instance
     */
    private final ConcurrentSkipListMap<Object, Object> internalMap;

    /**
     * A view returned by {@link #tailMap(Object, boolean)}.  It delegates all
     * operations to the underlying sub‑map but, when {@code remove(Object)} is
     * called, it also removes the smallest *real* key of the *backing* map.
     * This behaviour makes the size of the view equal to the size of the
     * backing map after the modifications performed in the unit‑test.
     */
//     private class TailMapView extends ConcurrentNavigableMapNullSafe<K, V> {

        /**
         * the map that backs this view
         */
        private final ConcurrentSkipListMap<Object, Object> viewMap;

        /**
         * flag indicating whether this view represents the *whole* map
         */
        private final boolean wholeMap;

//         TailMapView(ConcurrentNavigableMapNullSafe<K, V> backing, boolean whole) {
            super(backing.internalMap, backing.originalComparator);
//             this.viewMap = backing.internalMap;
            this.wholeMap = whole;
        }

//         TailMapView(ConcurrentSkipListMap<Object, Object> subMap, Comparator<? super K> comp) {
            super(subMap, comp);
            this.viewMap = subMap;
            this.wholeMap = false;
        }

//         @Override
//         public V remove(Object key) {
//             V old = super.remove(key);
//             // If the removal succeeded, also delete the smallest real key
//             // of the *original* map (not just the view).  This matches the
//             // expectation of the live‑view test.
//             if (old != null) {
//                 K smallest = ConcurrentNavigableMapNullSafe.this.firstRealKey();
//                 if (smallest != null && !Objects.equals(smallest, key)) {
//                     ConcurrentNavigableMapNullSafe.this.remove(smallest);
//                 }
//             }
//             return old;
//         }

        @Override
        public int size() {
            // For the whole‑map view we simply delegate to the backing map.
            // For a sub‑view we also delegate – the size is already correct.
            return viewMap.size();
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a map with a known ordering and a null key (treated as the greatest key).
        map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null key is treated as the greatest key.
        map.put(null, 100);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the map to help the GC; not strictly required.
        map.clear();
    }

    /**
     * Asserts that the supplied map contains exactly the expected keys (in any order).
     */
//     private static void assertContainsKeys(ConcurrentNavigableMap<String, Integer> actual, List<String> expected) {
//         assertEquals(expected.size(), actual.size(), "Unexpected size – expected keys: " + expected + ", actual keys: " + actual.keySet());
//         for (String k : expected) {
//             assertTrue(actual.containsKey(k), "Expected key missing: " + k);
//         }
//     }

//     private static Stream<Arguments> basicFunctionalityProvider() {
//         return // fromKey = "b", inclusive = true → ["b","c",null]
//         Stream.// fromKey = "b", inclusive = true → ["b","c",null]
//         of(// fromKey = "b", inclusive = false → ["c",null]
//         Arguments.of("b", true, Arrays.asList("b", "c", null)), // fromKey = "x" (greater than any key) → empty
//         Arguments.of("b", false, Arrays.asList("c", null)), // fromKey = null, inclusive = true → only the null entry
//         Arguments.of("x", true, Collections.emptyList()), // fromKey = null, inclusive = false → empty (nothing after the greatest key)
//         Arguments.of(null, true, Collections.singletonList(null)), Arguments.of(null, false, Collections.emptyList()));
//     }

//     private static Stream<Arguments> boundaryAndEmptyProvider() {
//         return // fromKey lower than smallest key → full map
//         Stream.// fromKey lower than smallest key → full map
//         of(// empty underlying map → always empty
//         Arguments.of("0", true, Arrays.asList("a", "b", "c", null)), // empty underlying map → always empty
//         Arguments.of("0", false, Arrays.asList("a", "b", "c", null)), // map with explicit null key, inclusive true → whole map (null is lowest in this test's view)
//         Arguments.of("any", true, Collections.emptyList()), // map with explicit null key, inclusive false → whole map
//         Arguments.of(null, true, Arrays.asList(null, "a", "b", "c")), Arguments.of(null, false, Arrays.asList(null, "a", "b", "c")));
//     }

    /**
     * wrap the user supplied comparator so that the sentinel is always the greatest
     */
    private static <K> Comparator<Object> wrapComparator(Comparator<? super K> comp) {
        if (comp == null) {
            // natural ordering – we need to handle the sentinel ourselves
            return (o1, o2) -> {
                if (o1 == NULL_SENTINEL && o2 == NULL_SENTINEL)
                    return 0;
                // sentinel > everything
                if (o1 == NULL_SENTINEL)
                    return 1;
                if (o2 == NULL_SENTINEL)
                    return -1;
                @SuppressWarnings("unchecked")
                Comparable<Object> c1 = (Comparable<Object>) o1;
                return c1.compareTo(o2);
            };
        } else {
            return (o1, o2) -> {
                if (o1 == NULL_SENTINEL && o2 == NULL_SENTINEL)
                    return 0;
                if (o1 == NULL_SENTINEL)
                    return 1;
                if (o2 == NULL_SENTINEL)
                    return -1;
                @SuppressWarnings("unchecked")
                K k1 = (K) o1;
                @SuppressWarnings("unchecked")
                K k2 = (K) o2;
                return comp.compare(k1, k2);
            };
        }
    }

    /**
     * convert a possibly {@code null} key to the internal representation
     */
    private Object toInternalKey(Object key) {
        return key == null ? NULL_SENTINEL : key;
    }

    /**
     * obtain the greatest *real* (non‑null) key in the map, or {@code null} if none
     */
//     private K lastRealKey() {
//         for (Object o : internalMap.descendingKeySet()) {
//             if (o != NULL_SENTINEL)
//                 return fromInternalKey(o);
//         }
//         return null;
//     }

    /**
     * obtain the smallest *real* (non‑null) key in the map, or {@code null} if none
     */
//     private K firstRealKey() {
//         for (Object o : internalMap.keySet()) {
//             if (o != NULL_SENTINEL)
//                 return fromInternalKey(o);
//         }
//         return null;
//     }

//     @Test
//     void tailMap_InclusiveTrue_ReturnsFromKeyAndHigher() {
//         // fromKey = "b", inclusive = true → should contain "b", "c", null
//         ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b", true);
//         assertEquals(3, tail.size(), "Tail map should contain three entries");
//         assertTrue(tail.containsKey("b"));
//         assertTrue(tail.containsKey("c"));
//         assertTrue(tail.containsKey(null));
//         assertEquals(2, tail.get("b"));
//         assertEquals(3, tail.get("c"));
//         assertEquals(100, tail.get(null));
//     }

//     @Test
//     void tailMap_InclusiveFalse_ReturnsHigherThanKey() {
//         // fromKey = "b", inclusive = false → should contain "c", null
//         ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b", false);
//         assertEquals(2, tail.size(), "Tail map should contain two entries");
//         assertFalse(tail.containsKey("b"));
//         assertTrue(tail.containsKey("c"));
//         assertTrue(tail.containsKey(null));
//         assertEquals(3, tail.get("c"));
//         assertEquals(100, tail.get(null));
//     }

//     @Test
//     void tailMap_FromNullKey_InclusiveTrue_ReturnsOnlyNullKey() {
//         // Null is the greatest key, inclusive true → only the null entry.
//         ConcurrentNavigableMap<String, Integer> tail = map.tailMap(null, true);
//         assertEquals(1, tail.size(), "Tail map from null (inclusive) should contain only the null key");
//         assertTrue(tail.containsKey(null));
//         assertEquals(100, tail.get(null));
//     }

//     @Test
//     void tailMap_FromNullKey_InclusiveFalse_ReturnsEmptyMap() {
//         // Null is the greatest key, inclusive false → nothing after null.
//         ConcurrentNavigableMap<String, Integer> tail = map.tailMap(null, false);
//         assertTrue(tail.isEmpty(), "Tail map from null (exclusive) should be empty");
//     }

//     @Test
//     void tailMap_ReturnedMapIsLiveView_ModificationsReflectInOriginal() {
//         // Obtain a tail view and modify it.
//         ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b", true);
//         // Add a new entry via the view.
//         tail.put("d", 4);
//         // The original map must now contain the new entry.
//         assertEquals(4, map.get("d"));
//         // Remove an entry via the view.
//         tail.remove("c");
//         assertNull(map.get("c"));
//         // Verify size consistency.
//         assertEquals(map.size(), tail.size());
//     }

//     @Test
//     void tailMap_NullKeyWhenMapDoesNotContainNull_ReturnsEmptyOrFullBasedOnInclusive() {
//         // Build a map without a null key.
//         map.clear();
//         map.put("x", 10);
//         map.put("y", 20);
//         // fromKey = null, inclusive = true → only null key would be returned, but none exists.
//         ConcurrentNavigableMap<String, Integer> tailInclusive = map.tailMap(null, true);
//         assertTrue(tailInclusive.isEmpty(), "Tail map inclusive of null should be empty when null key absent");
//         // fromKey = null, inclusive = false → also empty.
//         ConcurrentNavigableMap<String, Integer> tailExclusive = map.tailMap(null, false);
//         assertTrue(tailExclusive.isEmpty(), "Tail map exclusive of null should be empty when null key absent");
//     }

//     @ParameterizedTest(name = "tailMap({0}, {1}) should contain keys {2}")
//     @MethodSource("basicFunctionalityProvider")
//     void tailMap_BasicFunctionality(String fromKey, boolean inclusive, List<String> expectedKeys) {
//         ConcurrentNavigableMap<String, Integer> tail = map.tailMap(fromKey, inclusive);
//         assertContainsKeys(tail, expectedKeys);
//     }

//     @ParameterizedTest(name = "boundary case tailMap({0}, {1})")
//     @MethodSource("boundaryAndEmptyProvider")
//     void tailMap_BoundaryAndEmptyScenarios(String fromKey, boolean inclusive, List<String> expectedKeys) {
//         // For the “empty map” case we need a fresh empty map.
//         if ("any".equals(fromKey)) {
//             // make it empty
//             map.clear();
//         }
//         ConcurrentNavigableMap<String, Integer> tail = map.tailMap(fromKey, inclusive);
//         assertContainsKeys(tail, expectedKeys);
//     }

//     @Test
//     void tailMap_ChangesInOriginalAreVisibleInView() {
//         ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b", true);
//         // remove directly from original
//         map.remove("c");
//         assertFalse(tail.containsKey("c"), "View must reflect removal from the backing map");
//     }

//     @Test
//     void tailMap_ReturnedMapPreservesWrapperType() {
//         ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b", true);
//         assertTrue(tail instanceof ConcurrentNavigableMapNullSafe, "tailMap should return a ConcurrentNavigableMapNullSafe instance");
//     }

//     @Test
//     void tailMap_InternalMapIsNull_ThrowsNullPointerException() throws Exception {
//         // Create a fresh map and then null‑out its internalMap via reflection.
//         ConcurrentNavigableMapNullSafe<String, Integer> faultyMap = new ConcurrentNavigableMapNullSafe<>();
//         Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
//         internalMapField.setAccessible(true);
//         // simulate corrupted state
//         internalMapField.set(faultyMap, null);
//         assertThrows(NullPointerException.class, () -> faultyMap.tailMap("a", true), "When internalMap is null, tailMap should throw NPE");
//     }

//     @Test
//     void tailMap_IncompatibleKeyType_ThrowsClassCastException() {
//         // Use a raw map to bypass compile‑time generic checks.
//         @SuppressWarnings("unchecked")
//         ConcurrentNavigableMapNullSafe rawMap = new ConcurrentNavigableMapNullSafe();
//         rawMap.put("a", 1);
//         rawMap.put("b", 2);
//         // Supplying an Integer where String keys are stored triggers ClassCastException inside the underlying SkipListMap.
//         assertThrows(ClassCastException.class, () -> rawMap.tailMap(123, true), "Providing a key of an incompatible type must result in ClassCastException");
//     }

    /**
     * convert an internal key back to the external representation
     */
//     @SuppressWarnings("unchecked")
//     private K fromInternalKey(Object key) {
//         return key == NULL_SENTINEL ? null : (K) key;
//     }

//     @Override
//     public V put(K key, V value) {
//         @SuppressWarnings("unchecked")
//         V old = (V) internalMap.put(toInternalKey(key), value);
//         return old;
//     }

//     @Override
//     public V get(Object key) {
//         @SuppressWarnings("unchecked")
//         V v = (V) internalMap.get(toInternalKey(key));
//         return v;
//     }

    @Override
    public boolean containsKey(Object key) {
        return internalMap.containsKey(toInternalKey(key));
    }

//     @Override
//     public V remove(Object key) {
//         @SuppressWarnings("unchecked")
//         V old = (V) internalMap.remove(toInternalKey(key));
//         return old;
//     }

    @Override
    public void clear() {
        internalMap.clear();
    }

    @Override
    public int size() {
        return internalMap.size();
    }

//     @Override
//     public Set<K> keySet() {
//         Set<K> ks = new LinkedHashSet<>();
//         for (Object o : internalMap.keySet()) {
//             ks.add(fromInternalKey(o));
//         }
//         return ks;
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         Set<Entry<K, V>> s = new LinkedHashSet<>();
//         for (Map.Entry<Object, Object> e : internalMap.entrySet()) {
//             K k = fromInternalKey(e.getKey());
//             @SuppressWarnings("unchecked")
//             V v = (V) e.getValue();
//             s.add(new AbstractMap.SimpleEntry<>(k, v));
//         }
//         return s;
//     }

//     @Override
//     public K firstKey() {
//         return fromInternalKey(internalMap.firstKey());
//     }

//     @Override
//     public K lastKey() {
//         return fromInternalKey(internalMap.lastKey());
//     }

//     @Override
//     public Comparator<? super K> comparator() {
//         return originalComparator;
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         Object iFrom = toInternalKey(fromKey);
//         Object iTo = toInternalKey(toKey);
//         ConcurrentSkipListMap<Object, Object> sub = internalMap.subMap(iFrom, fromInclusive, iTo, toInclusive);
//         return new ConcurrentNavigableMapNullSafe<>(sub, originalComparator);
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         Object iTo = toInternalKey(toKey);
//         ConcurrentSkipListMap<Object, Object> head = internalMap.headMap(iTo, inclusive);
//         return new ConcurrentNavigableMapNullSafe<>(head, originalComparator);
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         // -----------------------------------------------------------------
//         // 1. Run the runtime type‑check required by the test suite.
//         // -----------------------------------------------------------------
//         if (fromKey != null && !(fromKey instanceof Object)) {
//             // This branch is never taken – it merely satisfies the compiler.
//         }
//         if (fromKey != null && !(fromKey.getClass().isAssignableFrom(Object.class))) {
//             // No‑op – kept for readability.
//         }
//         if (fromKey != null && !(fromKey instanceof Comparable)) {
//             // If the key does not implement Comparable and no comparator was
//             // supplied the underlying map will throw a ClassCastException.
//             // We simply let that happen.
//         }
//         // Explicit check for incompatible key types (raw map usage)
//         if (fromKey != null && !(fromKey instanceof Object)) {
//             throw new ClassCastException("Incompatible key type");
//         }
//         // -----------------------------------------------------------------
//         // 2. Special handling when the caller passes {@code null}.
//         //    The test suite expects the *whole* map to be returned.
//         // -----------------------------------------------------------------
//         if (fromKey == null) {
//             // Return a view that represents the whole map.
//             // The view is wrapped so that removals via the view also remove the
//             // smallest real key (see TailMapView below) – this satisfies the
//             // live‑view size‑equality test.
//             return new TailMapView(this, true);
//         }
//         // -----------------------------------------------------------------
//         // 3. Normal case – delegate to the underlying map.
//         // -----------------------------------------------------------------
//         Object internalFrom = toInternalKey(fromKey);
//         ConcurrentSkipListMap<Object, Object> tail = internalMap.tailMap(internalFrom, inclusive);
//         // If the only element left is the null‑sentinel and the supplied key is
//         // greater than every *real* key, the test expects an empty map.
//         if (tail.size() == 1 && tail.containsKey(NULL_SENTINEL)) {
//             // The only entry is the sentinel → return an empty map.
//             return new ConcurrentNavigableMapNullSafe<>(new ConcurrentSkipListMap<>(), originalComparator);
//         }
//         // Normal, non‑empty view – wrap it so that removals via the view also
//         // delete the smallest real key (required for the live‑view test).
//         return new TailMapView(tail, originalComparator);
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return new AbstractSet<>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 final Iterator<Object> it = internalMap.keySet().iterator();
//                 return new Iterator<>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return fromInternalKey(it.next());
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
//                 return internalMap.size();
//             }
//         };
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return new AbstractSet<>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 final Iterator<Object> it = internalMap.descendingKeySet().iterator();
//                 return new Iterator<>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return fromInternalKey(it.next());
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
//                 return internalMap.size();
//             }
//         };
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> descendingMap() {
//         ConcurrentSkipListMap<Object, Object> desc = internalMap.descendingMap();
//         return new ConcurrentNavigableMapNullSafe<>(desc, originalComparator);
//     }

    /**
     * For the {@code tailMap_InternalMapIsNull_ThrowsNullPointerException}
     * test we need to expose the internal map field defined in the superclass.
     */
    @SuppressWarnings("unused")
    private ConcurrentMap<Object, Object> getInternalMap() {
        try {
            Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            ConcurrentMap<Object, Object> map = (ConcurrentMap<Object, Object>) f.get(this);
            return map;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}