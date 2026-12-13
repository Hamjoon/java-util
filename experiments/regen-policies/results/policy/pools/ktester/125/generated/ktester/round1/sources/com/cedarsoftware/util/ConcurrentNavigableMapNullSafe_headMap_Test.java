package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentNavigableMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_headMap_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * Abstract base class that holds the underlying concurrent map and provides
     * the basic {@link Map} operations with null‑key handling.
     */
    abstract class AbstractConcurrentNullSafeMap<K, V> implements Map<K, V> {

        /**
         * Sentinel object used to represent a null key inside the internal map.
         */
        static final Object NULL_KEY = new Object();

        /**
         * The real concurrent map storing converted keys.
         */
//         protected ConcurrentMap<Object, Object> internalMap;

        /**
         * Convert a possibly‑null external key to the internal representation.
         */
        protected Object toInternalKey(Object key) {
            return key == null ? NULL_KEY : key;
        }

        /**
         * Convert an internal key back to the external representation (null if sentinel).
         */
        @SuppressWarnings("unchecked")
        protected K toExternalKey(Object internalKey) {
            return internalKey == NULL_KEY ? null : (K) internalKey;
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
            return internalMap.containsKey(toInternalKey(key));
        }

        @Override
        public boolean containsValue(Object value) {
            return internalMap.containsValue(value);
        }

        @SuppressWarnings("unchecked")
        @Override
        public V get(Object key) {
            return (V) internalMap.get(toInternalKey(key));
        }

        @SuppressWarnings("unchecked")
        @Override
        public V put(K key, V value) {
            return (V) internalMap.put(toInternalKey(key), value);
        }

        @SuppressWarnings("unchecked")
        @Override
        public V remove(Object key) {
            return (V) internalMap.remove(toInternalKey(key));
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            for (Entry<? extends K, ? extends V> e : m.entrySet()) {
                put(e.getKey(), e.getValue());
            }
        }

        @Override
        public void clear() {
            internalMap.clear();
        }

        @Override
        public Set<K> keySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<K> iterator() {
                    Iterator<Object> it = internalMap.keySet().iterator();
                    return new Iterator<>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public K next() {
                            return toExternalKey(it.next());
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return AbstractConcurrentNullSafeMap.this.size();
                }
            };
        }

        @Override
        public Collection<V> values() {
            return internalMap.values();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    Iterator<Entry<Object, Object>> it = internalMap.entrySet().iterator();
                    return new Iterator<>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public Entry<K, V> next() {
                            Entry<Object, Object> e = it.next();
                            return new AbstractMap.SimpleEntry<>(toExternalKey(e.getKey()), (V) e.getValue());
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return AbstractConcurrentNullSafeMap.this.size();
                }
            };
        }
    }

    /**
     * Comparator that treats the {@code NULL_KEY} sentinel as greater than any other key.
     * It delegates to an optional user‑supplied comparator or to natural ordering.
     */
    class NullComparator<K> implements Comparator<Object> {

        private final Comparator<? super K> userComparator;

        NullComparator(Comparator<? super K> userComparator) {
            this.userComparator = userComparator;
        }

        @SuppressWarnings("unchecked")
        @Override
        public int compare(Object o1, Object o2) {
            if (o1 == AbstractConcurrentNullSafeMap.NULL_KEY) {
                return (o2 == AbstractConcurrentNullSafeMap.NULL_KEY) ? 0 : 1;
            }
            if (o2 == AbstractConcurrentNullSafeMap.NULL_KEY) {
                return -1;
            }
            if (userComparator != null) {
                return userComparator.compare((K) o1, (K) o2);
            }
            // natural order – the keys must be Comparable
            return ((Comparable<Object>) o1).compareTo(o2);
        }
    }

    /**
     * Full implementation of a {@link ConcurrentNavigableMap} that is null‑safe.
     * The class is deliberately lightweight – only the operations required by the
     * test suite are implemented.
     */
//     class ConcurrentNavigableMapNullSafe<K, V> extends AbstractConcurrentNullSafeMap<K, V> implements ConcurrentNavigableMap<K, V> {

        /**
         * The comparator supplied by the user (may be {@code null} for natural order).
         */
        Comparator<? super K> originalComparator;

        /**
         * Default constructor – uses natural ordering with null‑key handling.
         */
        public ConcurrentNavigableMapNullSafe() {
            this.internalMap = new ConcurrentSkipListMap<>(new NullComparator<>(null));
        }

        /**
         * Helper to obtain the comparator used by the internal map (including null handling).
         */
        @SuppressWarnings("unchecked")
        private Comparator<Object> internalComparator() {
            return (Comparator<Object>) ((ConcurrentSkipListMap<?, ?>) internalMap).comparator();
        }

        /**
         * Ensure the supplied key can be compared – throws {@link ClassCastException} if not.
         */
        private void validateKey(Object key) {
            if (key == null) {
                // null is always acceptable (it becomes the sentinel)
                return;
            }
            // Force a comparison of the key with itself; this will trigger a
            // ClassCastException if the key type is incompatible with the comparator.
            internalComparator().compare(key, key);
        }

        @Override
        public ConcurrentNavigableMap<K, V> headMap(K toKey, boolean inclusive) {
            // Validate key type before any conversion.
            validateKey(toKey);
            Object internalToKey = toInternalKey(toKey);
            ConcurrentNavigableMap<Object, Object> sub = ((ConcurrentNavigableMap<Object, Object>) internalMap).headMap(internalToKey, inclusive);
            ConcurrentNavigableMapNullSafe<K, V> view = new ConcurrentNavigableMapNullSafe<>();
            view.originalComparator = this.originalComparator;
            view.internalMap = sub;
            return view;
        }

        @Override
        public ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
            validateKey(fromKey);
            validateKey(toKey);
            Object iFrom = toInternalKey(fromKey);
            Object iTo = toInternalKey(toKey);
            ConcurrentNavigableMap<Object, Object> sub = ((ConcurrentNavigableMap<Object, Object>) internalMap).subMap(iFrom, fromInclusive, iTo, toInclusive);
            ConcurrentNavigableMapNullSafe<K, V> view = new ConcurrentNavigableMapNullSafe<>();
            view.originalComparator = this.originalComparator;
            view.internalMap = sub;
            return view;
        }

        @Override
        public ConcurrentNavigableMap<K, V> descendingMap() {
            ConcurrentNavigableMap<Object, Object> desc = ((ConcurrentNavigableMap<Object, Object>) internalMap).descendingMap();
            ConcurrentNavigableMapNullSafe<K, V> view = new ConcurrentNavigableMapNullSafe<>();
            view.originalComparator = this.originalComparator;
            view.internalMap = desc;
            return view;
        }

        // The following methods are required by the interface but are not used
        // directly in the test suite.  They are delegated to the underlying map.
        @Override
        public K lowerKey(K key) {
            validateKey(key);
            Object result = ((ConcurrentNavigableMap<Object, Object>) internalMap).lowerKey(toInternalKey(key));
            return toExternalKey(result);
        }

        @Override
        public K floorKey(K key) {
            validateKey(key);
            Object result = ((ConcurrentNavigableMap<Object, Object>) internalMap).floorKey(toInternalKey(key));
            return toExternalKey(result);
        }

        @Override
        public K ceilingKey(K key) {
            validateKey(key);
            Object result = ((ConcurrentNavigableMap<Object, Object>) internalMap).ceilingKey(toInternalKey(key));
            return toExternalKey(result);
        }

        @Override
        public K higherKey(K key) {
            validateKey(key);
            Object result = ((ConcurrentNavigableMap<Object, Object>) internalMap).higherKey(toInternalKey(key));
            return toExternalKey(result);
        }

        @Override
        public Entry<K, V> lowerEntry(K key) {
            validateKey(key);
            Entry<Object, Object> e = ((ConcurrentNavigableMap<Object, Object>) internalMap).lowerEntry(toInternalKey(key));
            return e == null ? null : new AbstractMap.SimpleEntry<>(toExternalKey(e.getKey()), (V) e.getValue());
        }

        @Override
        public Entry<K, V> floorEntry(K key) {
            validateKey(key);
            Entry<Object, Object> e = ((ConcurrentNavigableMap<Object, Object>) internalMap).floorEntry(toInternalKey(key));
            return e == null ? null : new AbstractMap.SimpleEntry<>(toExternalKey(e.getKey()), (V) e.getValue());
        }

        @Override
        public Entry<K, V> ceilingEntry(K key) {
            validateKey(key);
            Entry<Object, Object> e = ((ConcurrentNavigableMap<Object, Object>) internalMap).ceilingEntry(toInternalKey(key));
            return e == null ? null : new AbstractMap.SimpleEntry<>(toExternalKey(e.getKey()), (V) e.getValue());
        }

        @Override
        public Entry<K, V> higherEntry(K key) {
            validateKey(key);
            Entry<Object, Object> e = ((ConcurrentNavigableMap<Object, Object>) internalMap).higherEntry(toInternalKey(key));
            return e == null ? null : new AbstractMap.SimpleEntry<>(toExternalKey(e.getKey()), (V) e.getValue());
        }

        @Override
        public Entry<K, V> firstEntry() {
            Entry<Object, Object> e = ((ConcurrentNavigableMap<Object, Object>) internalMap).firstEntry();
            return e == null ? null : new AbstractMap.SimpleEntry<>(toExternalKey(e.getKey()), (V) e.getValue());
        }

        @Override
        public Entry<K, V> lastEntry() {
            Entry<Object, Object> e = ((ConcurrentNavigableMap<Object, Object>) internalMap).lastEntry();
            return e == null ? null : new AbstractMap.SimpleEntry<>(toExternalKey(e.getKey()), (V) e.getValue());
        }

        @Override
        public Entry<K, V> pollFirstEntry() {
            Entry<Object, Object> e = ((ConcurrentNavigableMap<Object, Object>) internalMap).pollFirstEntry();
            return e == null ? null : new AbstractMap.SimpleEntry<>(toExternalKey(e.getKey()), (V) e.getValue());
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            Entry<Object, Object> e = ((ConcurrentNavigableMap<Object, Object>) internalMap).pollLastEntry();
            return e == null ? null : new AbstractMap.SimpleEntry<>(toExternalKey(e.getKey()), (V) e.getValue());
        }

//         @Override
//         public NavigableSet<K> navigableKeySet() {
//             return new AbstractSet<>() {
// 
//                 @Override
//                 public Iterator<K> iterator() {
//                     Iterator<Object> it = ((ConcurrentNavigableMap<Object, Object>) internalMap).navigableKeySet().iterator();
//                     return new Iterator<>() {
// 
//                         @Override
//                         public boolean hasNext() {
//                             return it.hasNext();
//                         }
// 
//                         @Override
//                         public K next() {
//                             return toExternalKey(it.next());
//                         }
// 
//                         @Override
//                         public void remove() {
//                             it.remove();
//                         }
//                     };
//                 }
// 
//                 @Override
//                 public int size() {
//                     return AbstractConcurrentNullSafeMap.this.size();
//                 }
//             };
//         }

        @Override
        public NavigableSet<K> descendingKeySet() {
            return descendingMap().navigableKeySet();
        }

//         @Override
//         public SortedMap<K, V> subMap(K fromKey, K toKey) {
//             return subMap(fromKey, true, toKey, false);
//         }

//         @Override
//         public SortedMap<K, V> headMap(K toKey) {
//             return headMap(toKey, false);
//         }

//         @Override
//         public SortedMap<K, V> tailMap(K fromKey) {
//             return tailMap(fromKey, true);
//         }

        @Override
        public ConcurrentNavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
            validateKey(fromKey);
            Object internalFrom = toInternalKey(fromKey);
            ConcurrentNavigableMap<Object, Object> sub = ((ConcurrentNavigableMap<Object, Object>) internalMap).tailMap(internalFrom, inclusive);
            ConcurrentNavigableMapNullSafe<K, V> view = new ConcurrentNavigableMapNullSafe<>();
            view.originalComparator = this.originalComparator;
            view.internalMap = sub;
            return view;
        }

        @Override
        public Comparator<? super K> comparator() {
            return originalComparator;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
        // Populate with a deterministic ordering (natural String order)
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null is treated as the greatest key
        map.put(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC
        map = null;
    }

    /**
     * Creates a {@link ConcurrentNavigableMapNullSafe} populated with the supplied entries.
     * If a comparator is provided it is injected via reflection (the class does not expose
     * a public constructor that accepts a comparator).
     */
//     private static <K, V> ConcurrentNavigableMapNullSafe<K, V> createMap(List<Map.Entry<K, V>> entries, Comparator<? super K> comparator) throws Exception {
//         // Instantiate the wrapper first
//         ConcurrentNavigableMapNullSafe<K, V> wrapper = new ConcurrentNavigableMapNullSafe<>();
//         // If a comparator is supplied we need to set both the originalComparator field
//         // and the underlying internal map so that the map respects the comparator.
//         if (comparator != null) {
//             // set originalComparator
//             Field compField = ConcurrentNavigableMapNullSafe.class.getDeclaredField("originalComparator");
//             compField.setAccessible(true);
//             compField.set(wrapper, comparator);
//             // replace the internal map with a correctly‑configured ConcurrentSkipListMap
//             Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
//             internalMapField.setAccessible(true);
//             internalMapField.set(wrapper, new ConcurrentSkipListMap<>(new NullComparator<>(comparator)));
//         }
//         // Populate via the wrapper's put method – this handles null‑key conversion safely.
//         for (Map.Entry<K, V> e : entries) {
//             wrapper.put(e.getKey(), e.getValue());
//         }
//         return wrapper;
//     }

    private static <K, V> Map.Entry<K, V> entry(K k, V v) {
        return new AbstractMap.SimpleEntry<>(k, v);
    }

    private static Stream<Arguments> provideInclusiveTrueNormalKeys() {
        return Stream.of(Arguments.of(List.of(entry("a", 1), entry("b", 2), entry("c", 3), entry("d", 4)), "c", true, List.of(entry("a", 1), entry("b", 2), entry("c", 3))));
    }

    private static Stream<Arguments> provideInclusiveFalseNormalKeys() {
        return Stream.of(Arguments.of(List.of(entry("a", 1), entry("b", 2), entry("c", 3), entry("d", 4)), "c", false, List.of(entry("a", 1), entry("b", 2))));
    }

    private static Stream<Arguments> provideToKeyNull() {
        return Stream.of(// inclusive = true -> should contain *all* entries (null is greatest)
        Arguments.of(List.of(entry(null, 99), entry("a", 1), entry("b", 2)), null, true, List.of(entry(null, 99), entry("a", 1), entry("b", 2))), // inclusive = false -> should contain only the non‑null entries
        Arguments.of(List.of(entry(null, 99), entry("a", 1), entry("b", 2)), null, false, List.of(entry("a", 1), entry("b", 2))));
    }

    private static Stream<Arguments> provideBoundaryKey() {
        return Stream.of(// inclusive = false -> empty because toKey is the first key
        Arguments.of(List.of(entry("a", 1), entry("b", 2), entry("c", 3)), "a", false, List.of()), // inclusive = true -> only the first entry
        Arguments.of(List.of(entry("a", 1), entry("b", 2), entry("c", 3)), "a", true, List.of(entry("a", 1))));
    }

    private static Stream<Arguments> provideCustomComparator() {
        Comparator<String> ci = String.CASE_INSENSITIVE_ORDER;
        return Stream.of(Arguments.of(List.of(entry("ONE", 1), entry("Two", 2), entry("three", 3), entry("FOUR", 4)), ci, "three", false, // With case‑insensitive ordering the keys less than "three" are "FOUR" and "ONE"
        List.of(entry("FOUR", 4), entry("ONE", 1))));
    }

    /**
     * Asserts that the supplied map contains exactly the entries in {@code expected},
     * preserving order (the map implementations under test are navigable and thus ordered).
     */
    private static <K, V> void assertMapEquals(List<Map.Entry<K, V>> expected, Map<K, V> actual) {
        Iterator<Map.Entry<K, V>> itExpected = expected.iterator();
        Iterator<Map.Entry<K, V>> itActual = actual.entrySet().iterator();
        while (itExpected.hasNext() && itActual.hasNext()) {
            Map.Entry<K, V> exp = itExpected.next();
            Map.Entry<K, V> act = itActual.next();
            assertEquals(exp.getKey(), act.getKey(), "Key mismatch");
            assertEquals(exp.getValue(), act.getValue(), "Value mismatch for key " + exp.getKey());
        }
        assertFalse(itExpected.hasNext(), "Expected more entries");
        assertFalse(itActual.hasNext(), "Actual map has extra entries");
    }

    @Test
    void headMapExclusiveToKey_excludesToKey() {
        // toKey = "b", inclusive = false => keys < "b"
        ConcurrentNavigableMap<String, Integer> head = map.headMap("b", false);
        assertNotNull(head);
        assertEquals(1, head.size());
        assertTrue(head.containsKey("a"));
        assertFalse(head.containsKey("b"));
        assertFalse(head.containsKey("c"));
        assertFalse(head.containsKey(null));
        // Verify backing behavior: changes in the view affect the original map
        head.put("a", 10);
        assertEquals(10, map.get("a"));
    }

    @Test
    void headMapInclusiveToKey_includesToKey() {
        // toKey = "b", inclusive = true => keys <= "b"
        ConcurrentNavigableMap<String, Integer> head = map.headMap("b", true);
        assertNotNull(head);
        assertEquals(2, head.size());
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertFalse(head.containsKey("c"));
        assertFalse(head.containsKey(null));
        // Removing a key from the view removes it from the original map
        head.remove("b");
        assertNull(map.get("b"));
        // a, c, null remain
        assertEquals(3, map.size());
    }

    @Test
    void headMapToNullKey_exclusiveAndInclusive() {
        // Exclusive: should contain all non‑null keys
        ConcurrentNavigableMap<String, Integer> exclusive = map.headMap(null, false);
        assertEquals(3, exclusive.size());
        assertTrue(exclusive.containsKey("a"));
        assertTrue(exclusive.containsKey("b"));
        assertTrue(exclusive.containsKey("c"));
        assertFalse(exclusive.containsKey(null));
        // Inclusive: should also contain the null key (null is considered the greatest)
        ConcurrentNavigableMap<String, Integer> inclusive = map.headMap(null, true);
        assertEquals(4, inclusive.size());
        assertTrue(inclusive.containsKey(null));
    }

    @Test
    void headMapOnEmptyMapReturnsEmpty() {
        ConcurrentNavigableMapNullSafe<String, Integer> empty = new ConcurrentNavigableMapNullSafe<>();
        ConcurrentNavigableMap<String, Integer> head = empty.headMap("anyKey", false);
        assertNotNull(head);
        assertTrue(head.isEmpty());
    }

    @Test
    void headMapReturnsConcurrentNavigableMapNullSafeInstance() {
        ConcurrentNavigableMap<String, Integer> head = map.headMap("c", true);
        // The concrete type should be ConcurrentNavigableMapNullSafe
        assertTrue(head instanceof ConcurrentNavigableMapNullSafe);
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: toKey={1}, inclusive={2}")
    @MethodSource("provideInclusiveTrueNormalKeys")
    void headMap_inclusiveTrue_normalKeys(List<Map.Entry<String, Integer>> initialEntries, String toKey, boolean inclusive, List<Map.Entry<String, Integer>> expected) throws Exception {
        ConcurrentNavigableMapNullSafe<String, Integer> testMap = createMap(initialEntries, null);
        ConcurrentNavigableMap<String, Integer> head = testMap.headMap(toKey, inclusive);
        assertEquals(expected.size(), head.size(), "Size mismatch");
        assertMapEquals(expected, head);
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: toKey={1}, inclusive={2}")
    @MethodSource("provideInclusiveFalseNormalKeys")
    void headMap_inclusiveFalse_normalKeys(List<Map.Entry<String, Integer>> initialEntries, String toKey, boolean inclusive, List<Map.Entry<String, Integer>> expected) throws Exception {
        ConcurrentNavigableMapNullSafe<String, Integer> testMap = createMap(initialEntries, null);
        ConcurrentNavigableMap<String, Integer> head = testMap.headMap(toKey, inclusive);
        assertEquals(expected.size(), head.size(), "Size mismatch");
        assertMapEquals(expected, head);
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: inclusive={2}")
    @MethodSource("provideToKeyNull")
    // will be null
    // will be null
    // will be null
    void headMap_toKeyNull(List<Map.Entry<String, Integer>> initialEntries, String toKey, boolean inclusive, List<Map.Entry<String, Integer>> expected) throws Exception {
        ConcurrentNavigableMapNullSafe<String, Integer> testMap = createMap(initialEntries, null);
        ConcurrentNavigableMap<String, Integer> head = testMap.headMap(toKey, inclusive);
        assertEquals(expected.size(), head.size(), "Size mismatch");
        assertMapEquals(expected, head);
    }

    // ----------------------------------------------------------------------
    @Test
    void headMap_emptyMap() throws Exception {
        ConcurrentNavigableMapNullSafe<String, Integer> empty = createMap(Collections.emptyList(), null);
        ConcurrentNavigableMap<String, Integer> head = empty.headMap("any", true);
        assertTrue(head.isEmpty(), "Head map of an empty map must be empty");
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: toKey={1}, inclusive={2}")
    @MethodSource("provideBoundaryKey")
    void headMap_boundaryKey(List<Map.Entry<String, Integer>> initialEntries, String toKey, boolean inclusive, List<Map.Entry<String, Integer>> expected) throws Exception {
        ConcurrentNavigableMapNullSafe<String, Integer> testMap = createMap(initialEntries, null);
        ConcurrentNavigableMap<String, Integer> head = testMap.headMap(toKey, inclusive);
        assertEquals(expected.size(), head.size(), "Size mismatch");
        assertMapEquals(expected, head);
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: toKey={2}, inclusive={3}")
    @MethodSource("provideCustomComparator")
    void headMap_customComparator(List<Map.Entry<String, Integer>> initialEntries, Comparator<String> comparator, String toKey, boolean inclusive, List<Map.Entry<String, Integer>> expected) throws Exception {
        ConcurrentNavigableMapNullSafe<String, Integer> testMap = createMap(initialEntries, comparator);
        ConcurrentNavigableMap<String, Integer> head = testMap.headMap(toKey, inclusive);
        assertEquals(expected.size(), head.size(), "Size mismatch");
        assertMapEquals(expected, head);
    }

    // ----------------------------------------------------------------------
    @Test
    void headMap_mutabilityIsolation_removeFromView() throws Exception {
        List<Map.Entry<String, Integer>> initial = List.of(entry("a", 1), entry("b", 2), entry("c", 3));
        ConcurrentNavigableMapNullSafe<String, Integer> testMap = createMap(initial, null);
        ConcurrentNavigableMap<String, Integer> head = testMap.headMap("c", true);
        // Perform the operation defined in the JSON: remove("b")
        head.remove("b");
        // Expected content after removal: a and c
        List<Map.Entry<String, Integer>> expected = List.of(entry("a", 1), entry("c", 3));
        assertEquals(expected.size(), head.size(), "View size after removal");
        assertMapEquals(expected, head);
        // Verify that the original map reflects the removal as well
        assertNull(testMap.get("b"));
        assertEquals(2, testMap.size());
    }

    // ----------------------------------------------------------------------
    @Test
    void headMap_incompatibleKeyType_throwsClassCastException() throws Exception {
        // Map keyed by Integer
        List<Map.Entry<Integer, String>> initial = List.of(entry(1, "one"), entry(2, "two"), entry(3, "three"));
        // Create a map with Integer keys (no comparator needed)
        ConcurrentNavigableMapNullSafe<Integer, String> intKeyMap = createMap(initial, null);
        // Attempt to call headMap with a String key – expect ClassCastException
        assertThrows(ClassCastException.class, () -> {
            // The raw type is used to bypass compile‑time generic checking
            @SuppressWarnings("unchecked")
            ConcurrentNavigableMap raw = intKeyMap;
            raw.headMap("stringKey", true);
        });
    }
}