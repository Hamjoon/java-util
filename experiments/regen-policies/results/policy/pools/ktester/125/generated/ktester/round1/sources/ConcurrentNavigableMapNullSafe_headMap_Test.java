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
    private static <K, V> ConcurrentNavigableMapNullSafe<K, V> createMap(List<Map.Entry<K, V>> entries, Comparator<? super K> comparator) throws Exception {
        // Underlying map – a ConcurrentSkipListMap that can accept a custom comparator
        ConcurrentSkipListMap<K, V> internal = (comparator == null) ? new ConcurrentSkipListMap<>() : new ConcurrentSkipListMap<>(comparator);
        // Populate the internal map (null keys are allowed via the null‑safe wrapper)
        for (Map.Entry<K, V> e : entries) {
            internal.put(e.getKey(), e.getValue());
        }
        // Instantiate the null‑safe wrapper using the default constructor
        ConcurrentNavigableMapNullSafe<K, V> wrapper = new ConcurrentNavigableMapNullSafe<>();
        // Inject the internal map and comparator via reflection
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(wrapper, internal);
        if (comparator != null) {
            Field compField = ConcurrentNavigableMapNullSafe.class.getDeclaredField("originalComparator");
            compField.setAccessible(true);
            compField.set(wrapper, comparator);
        }
        return wrapper;
    }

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
        return Stream.of(// inclusive = true -> should contain the null key entry
        Arguments.of(List.of(entry(null, 99), entry("a", 1), entry("b", 2)), null, true, List.of(entry(null, 99))), // inclusive = false -> null key excluded, empty result
        Arguments.of(List.of(entry(null, 99), entry("a", 1), entry("b", 2)), null, false, List.of()));
    }

    private static Stream<Arguments> provideBoundaryKey() {
        return Stream.of(// inclusive = false -> empty because toKey is the first key
        Arguments.of(List.of(entry("a", 1), entry("b", 2), entry("c", 3)), "a", false, List.of()), // inclusive = true -> only the first entry
        Arguments.of(List.of(entry("a", 1), entry("b", 2), entry("c", 3)), "a", true, List.of(entry("a", 1))));
    }

    private static Stream<Arguments> provideCustomComparator() {
        Comparator<String> caseInsensitive = String.CASE_INSENSITIVE_ORDER;
        return Stream.of(Arguments.of(List.of(entry("ONE", 1), entry("Two", 2), entry("three", 3), entry("FOUR", 4)), caseInsensitive, "three", false, List.of(entry("ONE", 1), entry("Two", 2))));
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
    void // will be null
    headMap_toKeyNull(// will be null
    List<Map.Entry<String, Integer>> initialEntries, String toKey, boolean inclusive, List<Map.Entry<String, Integer>> expected) throws Exception {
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
