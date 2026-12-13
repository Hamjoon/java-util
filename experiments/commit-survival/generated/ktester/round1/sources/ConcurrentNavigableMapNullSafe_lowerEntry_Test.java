package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;

class ConcurrentNavigableMapNullSafe_lowerEntry_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    private ConcurrentNavigableMapNullSafe<String, Integer> stringMap;

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
        stringMap = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid cross‑test contamination.
        if (map != null) {
            map.clear();
        }
    }

    /**
     * Puts a collection of (key,value) pairs into the supplied map.
     */
    private <K, V> void putAll(ConcurrentNavigableMapNullSafe<K, V> map, Map<K, V> entries) {
        entries.forEach(map::put);
    }

    /**
     * Uses reflection to replace the private {@code internalMap} field.
     */
    private void setInternalMap(Object mapInstance, Object newInternalMap) throws Exception {
        Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        f.setAccessible(true);
        f.set(mapInstance, newInternalMap);
    }

    /**
     * Retrieves the private {@code internalMap} field (for assertions).
     */
    private Object getInternalMap(Object mapInstance) throws Exception {
        Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        f.setAccessible(true);
        return f.get(mapInstance);
    }

    private static Stream<Arguments> typicalBehaviourProvider() {
        return Stream.of(// key = 3 -> lower entry is 2
        Arguments.of(3, 2, "b"), // key = 100 -> lower entry is greatest key (3)
        Arguments.of(100, 3, "c"));
    }

    private static Stream<Arguments> noLowerEntryProvider() {
        return Stream.of(// smallest key
        Arguments.of(1, null, null), // below any key
        Arguments.of(-5, null, null), // null key (sentinel treated as lowest)
        Arguments.of(null, null, null));
    }

    private static Stream<Arguments> emptyMapProvider() {
        // Cast null to Object to avoid varargs ambiguity warning
        return Stream.of(Arguments.of(42), Arguments.of((Object) null));
    }

    @Test
    void testLowerEntryExactKey() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        Map.Entry<String, Integer> entry = map.lowerEntry("b");
        assertNotNull(entry, "lowerEntry should return an entry when a lower key exists");
        assertEquals("a", entry.getKey(), "The key of the returned entry should be the greatest key less than the argument");
        assertEquals(1, entry.getValue());
    }

    @Test
    void testLowerEntryKeyNotPresent() {
        map.put("a", 1);
        map.put("c", 3);
        Map.Entry<String, Integer> entry = map.lowerEntry("b");
        assertNotNull(entry, "lowerEntry should return the greatest key less than the argument even if the argument is absent");
        assertEquals("a", entry.getKey());
        assertEquals(1, entry.getValue());
    }

    @Test
    void testLowerEntryFirstKeyReturnsNull() {
        map.put("a", 1);
        map.put("b", 2);
        assertNull(map.lowerEntry("a"), "There is no key less than the smallest key");
    }

    @Test
    void testLowerEntryWithNullKey() {
        // According to the class contract, null keys are considered last.
        map.put("a", 1);
        map.put("b", 2);
        map.put(null, 99);
        Map.Entry<String, Integer> entry = map.lowerEntry(null);
        assertNotNull(entry, "lowerEntry(null) should return the greatest non‑null key");
        assertEquals("b", entry.getKey());
        assertEquals(2, entry.getValue());
    }

    @Test
    void testLowerEntryEmptyMap() {
        assertNull(map.lowerEntry("anyKey"), "lowerEntry on an empty map must return null");
    }

    @ParameterizedTest(name = "lowerEntry({0}) returns entry [{1} -> \"{2}\"]")
    @MethodSource("typicalBehaviourProvider")
    void testLowerEntry_TypicalBehavior(Integer key, Integer expectedKey, String expectedValue) {
        // map: {1->"a", 2->"b", 3->"c"}
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        putAll(map, Map.of(1, "a", 2, "b", 3, "c"));
        Map.Entry<Integer, String> entry = map.lowerEntry(key);
        assertNotNull(entry, "Expected a non‑null entry");
        assertEquals(expectedKey, entry.getKey(), "Incorrect lower key");
        assertEquals(expectedValue, entry.getValue(), "Incorrect lower value");
    }

    @ParameterizedTest(name = "lowerEntry({0}) returns null")
    @MethodSource("noLowerEntryProvider")
    void testLowerEntry_NoLowerEntry(Object key, Object ignoredKey, Object ignoredValue) {
        // map: {1->"a", 2->"b", 3->"c"}
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        putAll(map, Map.of(1, "a", 2, "b", 3, "c"));
        @SuppressWarnings("unchecked")
        Map.Entry<Integer, String> entry = (Map.Entry<Integer, String>) map.lowerEntry((Integer) key);
        assertNull(entry, "Expected null when there is no lower entry");
    }

    @ParameterizedTest(name = "lowerEntry({0}) on empty map returns null")
    @MethodSource("emptyMapProvider")
    void testLowerEntry_EmptyMap(Object key) {
        // map is empty
        Map.Entry<?, ?> entry = stringMap.lowerEntry((String) key);
        assertNull(entry, "Empty map must return null for any key");
    }

    @Test
    void testLowerEntry_NullKeyWhenMapContainsNullKey() {
        // map contains null key and other entries
        stringMap.put(null, 99);
        stringMap.put("a", 1);
        stringMap.put("b", 2);
        // According to the JSON spec, null is treated as the lowest key → lowerEntry(null) == null
        assertNull(stringMap.lowerEntry(null), "When null is the lowest key, lowerEntry(null) must return null");
        // lowerEntry(0) (where 0 is a non‑existent key) should return the null‑key entry
        Map.Entry<String, Integer> entry = stringMap.lowerEntry("0");
        assertNotNull(entry, "Expected entry for null key when looking up a greater key");
        assertNull(entry.getKey(), "Returned entry should have a null key");
        assertEquals(99, entry.getValue(), "Returned entry should contain the null‑key value");
    }

    @Test
    void testLowerEntry_CustomComparator_DescendingOrder() throws Exception {
        Comparator<Integer> descending = Comparator.<Integer>reverseOrder();
        // Build a ConcurrentSkipListMap with the descending comparator
        ConcurrentSkipListMap<Integer, String> internal = new ConcurrentSkipListMap<>(descending);
        internal.putAll(Map.of(1, "a", 2, "b", 3, "c"));
        // Inject the custom internal map via reflection
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        setInternalMap(map, internal);
        // In descending order, keys are viewed as 3,2,1. lowerEntry(2) => 3
        Map.Entry<Integer, String> entry = map.lowerEntry(2);
        assertNotNull(entry);
        assertEquals(3, entry.getKey());
        assertEquals("c", entry.getValue());
        // lowerEntry(3) => null because 3 is the highest (first) key in descending order
        assertNull(map.lowerEntry(3), "No key strictly less than 3 in descending order");
    }

    @Test
    void testLowerEntry_TypeMismatch_ThrowsClassCastException() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        // Supplying a String key to a map that expects Integer keys
        assertThrows(ClassCastException.class, () -> intMap.lowerEntry((Integer) (Object) "stringKey"), "Providing a key of the wrong type must result in ClassCastException");
    }

    @Test
    void testLowerEntry_EntryMutationReflectsInMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        Map.Entry<Integer, String> entry = map.lowerEntry(3);
        assertNotNull(entry);
        assertEquals(2, entry.getKey());
        assertEquals("b", entry.getValue());
        // Mutate the entry
        entry.setValue("newB");
        // Verify mutation is visible through the map
        assertEquals("newB", map.get(2), "Map should reflect the mutated entry value");
        // Subsequent call should return the updated value
        Map.Entry<Integer, String> entry2 = map.lowerEntry(3);
        assertEquals("newB", entry2.getValue(), "Subsequent lowerEntry should see the updated value");
    }

    @Test
    void testLowerEntry_BoundaryIntegerValues() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        // Integer.MAX_VALUE -> greatest existing entry (3)
        Map.Entry<Integer, String> maxEntry = map.lowerEntry(Integer.MAX_VALUE);
        assertNotNull(maxEntry);
        assertEquals(3, maxEntry.getKey());
        assertEquals("c", maxEntry.getValue());
        // Integer.MIN_VALUE -> no lower entry
        assertNull(map.lowerEntry(Integer.MIN_VALUE), "lowerEntry(Integer.MIN_VALUE) must return null");
    }

    @Test
    void testLowerEntry_NullKeyPresent_NonNullLookup() {
        // Map: null->"nullVal", 1->"a", 3->"b"
        stringMap.put(null, 0);
        stringMap.put("1", 1);
        stringMap.put("3", 3);
        // According to the JSON expectation, null is considered the lowest key.
        // Therefore, for any positive key the greatest key strictly less than it is null.
        Map.Entry<String, Integer> entry = stringMap.lowerEntry("5");
        assertNotNull(entry);
        assertNull(entry.getKey(), "Expected the null key entry");
        assertEquals(0, entry.getValue());
    }

    @Test
    void testLowerEntry_UnderlyingMapTypeMismatch() throws Exception {
        // Replace internalMap with a plain HashMap (not a ConcurrentSkipListMap)
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        setInternalMap(map, new HashMap<>());
        // The cast inside lowerEntry should now fail
        assertThrows(ClassCastException.class, () -> map.lowerEntry("any"), "Casting internalMap to ConcurrentSkipListMap must throw ClassCastException");
    }

    @Test
    void testLowerEntry_ComparatorThrowsIllegalStateException() throws Exception {
        Comparator<Integer> throwingComparator = (a, b) -> {
            if ((a != null && a.equals(5)) || (b != null && b.equals(5))) {
                throw new IllegalStateException("Comparator forced failure for value 5");
            }
            return Integer.compare(a, b);
        };
        ConcurrentSkipListMap<Integer, String> internal = new ConcurrentSkipListMap<>(throwingComparator);
        internal.putAll(Map.of(1, "a", 2, "b", 5, "five"));
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        setInternalMap(map, internal);
        assertThrows(IllegalStateException.class, () -> map.lowerEntry(5), "Comparator throwing IllegalStateException must propagate");
    }

    @Test
    void testLowerEntry_ComparatorDisallowsNullKeys() throws Exception {
        Comparator<Integer> nullDisallowing = (a, b) -> {
            if (a == null || b == null) {
                throw new NullPointerException("Null keys not permitted");
            }
            return Integer.compare(a, b);
        };
        ConcurrentSkipListMap<Integer, String> internal = new ConcurrentSkipListMap<>(nullDisallowing);
        internal.putAll(Map.of(1, "a", 2, "b"));
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        setInternalMap(map, internal);
        assertThrows(NullPointerException.class, () -> map.lowerEntry(null), "Comparator that rejects null must cause NullPointerException");
    }

    @Test
    void testLowerEntry_InternalMapNull() throws Exception {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        // Force internalMap to null
        setInternalMap(map, null);
        assertThrows(NullPointerException.class, () -> map.lowerEntry("any"), "Dereferencing a null internalMap must throw NullPointerException");
    }
}
