package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map.Entry;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_lowerEntry_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test and populate it with a deterministic set of entries.
        map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null is considered last in the natural ordering
        map.put(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC and ensure no cross‑test contamination.
        map = null;
    }

    /**
     * Helper to populate a map from a list of key/value pairs.
     */
    private static <K, V> ConcurrentNavigableMapNullSafe<K, V> populate(Map<K, V> source) {
        ConcurrentNavigableMapNullSafe<K, V> m = new ConcurrentNavigableMapNullSafe<>();
        source.forEach(m::put);
        return m;
    }

    static Stream<Arguments> lowerEntryFunctionalityProvider() {
        return Stream.of(// empty map, any key → null
        Arguments.of(Collections.emptyMap(), "anyKey", null), // empty map, null key → null
        Arguments.of(Collections.emptyMap(), null, null), // map with entries, null key → null (null is lowest)
        Arguments.of(mapOf(entry("a", 1), entry("c", 3), entry("e", 5)), null, null), // map ["b",2],["d",4] key "a" → null
        Arguments.of(mapOf(entry("b", 2), entry("d", 4)), "a", null), // same map, key exactly smallest "b" → null
        Arguments.of(mapOf(entry("b", 2), entry("d", 4)), "b", null), // map ["a",1],["c",3],["e",5] key "b" → entry a
        Arguments.of(mapOf(entry("a", 1), entry("c", 3), entry("e", 5)), "b", entry("a", 1)), // key "c" → entry a
        Arguments.of(mapOf(entry("a", 1), entry("c", 3), entry("e", 5)), "c", entry("a", 1)), // key "f" → greatest entry e
        Arguments.of(mapOf(entry("a", 1), entry("c", 3), entry("e", 5)), "f", entry("e", 5)), // string keys example
        Arguments.of(mapOf(entry("apple", "red"), entry("banana", "yellow"), entry("cherry", "red")), "banana", entry("apple", "red")), // first key "apple" → null
        Arguments.of(mapOf(entry("apple", "red"), entry("banana", "yellow"), entry("cherry", "red")), "apple", null));
    }

    static Stream<Arguments> lowerEntryWithNullKeyProvider() {
        Map<String, Integer> mapWithNull = new LinkedHashMap<>();
        mapWithNull.put(null, 0);
        mapWithNull.put("a", 1);
        mapWithNull.put("c", 3);
        return Stream.of(// lowerEntry("a") should return the null‑key entry
        Arguments.of(mapWithNull, "a", entry(null, 0)), // lowerEntry(null) → null (null is treated as lowest)
        Arguments.of(mapWithNull, null, null), // lowerEntry("b") → entry "a"
        Arguments.of(mapWithNull, "b", entry("a", 1)));
    }

    static Stream<Arguments> lowerEntryReverseComparatorProvider() {
        // The map is constructed with a descending comparator: c < b < a
        return Stream.of(Arguments.of(mapOf(entry("a", 1), entry("b", 2), entry("c", 3)), "b", entry("c", 3)), Arguments.of(mapOf(entry("a", 1), entry("b", 2), entry("c", 3)), "c", null), Arguments.of(mapOf(entry("a", 1), entry("b", 2), entry("c", 3)), "a", entry("b", 2)));
    }

    static Stream<Arguments> lowerEntryIntegerKeysProvider() {
        Map<Integer, String> map = new LinkedHashMap<>();
        map.put(1, null);
        map.put(3, "three");
        map.put(5, null);
        return Stream.of(Arguments.of(map, 4, entry(3, "three")), Arguments.of(map, 1, null));
    }

    /**
     * Simple key/value holder used to describe expected results.
     */
    private static <K, V> Entry<K, V> entry(K key, V value) {
        return new AbstractMap.SimpleEntry<>(key, value);
    }

    @Test
    void lowerEntry_WithExistingKey_ReturnsEntryWithImmediateLowerKey() {
        // "b" has an immediate lower key "a"
        Entry<String, Integer> entry = map.lowerEntry("b");
        assertNotNull(entry, "lowerEntry should return a non‑null entry for key \"b\"");
        assertEquals("a", entry.getKey(), "The key of the returned entry should be the immediate lower key");
        assertEquals(1, entry.getValue(), "The value should correspond to the lower key");
    }

    @Test
    void lowerEntry_WithFirstKey_ReturnsNull() {
        // "a" is the smallest key; there is no lower entry.
        Entry<String, Integer> entry = map.lowerEntry("a");
        assertNull(entry, "lowerEntry should return null when there is no lower key");
    }

    @Test
    void lowerEntry_WithKeyGreaterThanAll_ReturnsGreatestEntry() {
        // "d" is greater than any existing key; the greatest entry is for "c".
        Entry<String, Integer> entry = map.lowerEntry("d");
        assertNotNull(entry, "lowerEntry should return the greatest entry when key is beyond the map range");
        assertEquals("c", entry.getKey());
        assertEquals(3, entry.getValue());
    }

    @Test
    void lowerEntry_WithKeyBetweenExistingKeys_ReturnsCorrectEntry() {
        // "bb" is between "b" and "c"; lower entry should be "b".
        Entry<String, Integer> entry = map.lowerEntry("bb");
        assertNotNull(entry);
        assertEquals("b", entry.getKey());
        assertEquals(2, entry.getValue());
    }

    @Test
    void lowerEntry_WithNullKey_ConsidersNullAsLast_ReturnsGreatestNonNullEntry() {
        // According to the class contract, null keys are treated as the greatest element.
        // Therefore lowerEntry(null) should give the entry with the highest non‑null key ("c").
        Entry<String, Integer> entry = map.lowerEntry(null);
        assertNotNull(entry, "lowerEntry(null) should return the greatest non‑null entry");
        assertEquals("c", entry.getKey());
        assertEquals(3, entry.getValue());
    }

    @Test
    void lowerEntry_WithNullKey_AndOnlyNullEntry_ReturnsNull() {
        // Create a map that only contains a null key.
        ConcurrentNavigableMapNullSafe<String, Integer> onlyNullMap = new ConcurrentNavigableMapNullSafe<>();
        onlyNullMap.put(null, 42);
        Entry<String, Integer> entry = onlyNullMap.lowerEntry(null);
        assertNull(entry, "When the map only contains a null key, lowerEntry(null) should be null");
    }

    @ParameterizedTest(name = "[{index}] lowerEntry on map {0} with key ''{1}''")
    @MethodSource("lowerEntryFunctionalityProvider")
    void lowerEntry_Functionality(Map<String, Object> initialEntries, Object key, Entry<String, Object> expected) {
        // Build a map with the supplied entries (type erasure is fine for the test)
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe<String, Object> testMap = populate(initialEntries);
        @SuppressWarnings("unchecked")
        Entry<String, Object> result = (Entry<String, Object>) testMap.lowerEntry((String) key);
        if (expected == null) {
            assertNull(result, "Expected null for lowerEntry(" + key + ")");
        } else {
            assertNotNull(result, "Expected a non‑null entry for lowerEntry(" + key + ")");
            assertEquals(expected.getKey(), result.getKey(), "Key mismatch");
            assertEquals(expected.getValue(), result.getValue(), "Value mismatch");
        }
    }

    @ParameterizedTest(name = "[{index}] lowerEntry with null key map, key=''{1}''")
    @MethodSource("lowerEntryWithNullKeyProvider")
    void lowerEntry_WithExplicitNullKey(Map<String, Integer> initialEntries, Object key, Entry<String, Integer> expected) {
        ConcurrentNavigableMapNullSafe<String, Integer> testMap = populate(initialEntries);
        Entry<String, Integer> result = testMap.lowerEntry((String) key);
        if (expected == null) {
            assertNull(result, "Expected null for lowerEntry(" + key + ")");
        } else {
            assertNotNull(result, "Expected a non‑null entry");
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    @ParameterizedTest(name = "[{index}] reverse comparator lowerEntry key=''{1}''")
    @MethodSource("lowerEntryReverseComparatorProvider")
    void lowerEntry_WithReverseComparator(Map<String, Integer> initialEntries, String key, Entry<String, Integer> expected) {
        // Build a map that uses a reverse (descending) comparator.
        ConcurrentNavigableMapNullSafe<String, Integer> testMap = new ConcurrentNavigableMapNullSafe<>(Comparator.reverseOrder());
        initialEntries.forEach(testMap::put);
        Entry<String, Integer> result = testMap.lowerEntry(key);
        if (expected == null) {
            assertNull(result, "Expected null for lowerEntry(" + key + ") with reverse comparator");
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    @ParameterizedTest(name = "[{index}] integer keys lowerEntry key={1}")
    @MethodSource("lowerEntryIntegerKeysProvider")
    void lowerEntry_WithIntegerKeys(Map<Integer, String> initialEntries, Integer key, Entry<Integer, String> expected) {
        ConcurrentNavigableMapNullSafe<Integer, String> testMap = new ConcurrentNavigableMapNullSafe<>();
        initialEntries.forEach(testMap::put);
        Entry<Integer, String> result = testMap.lowerEntry(key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    @Test
    void lowerEntry_EntryMutation_UpdatesUnderlyingMap() {
        // Map contains "a"->1 and "c"->3
        ConcurrentNavigableMapNullSafe<String, Integer> testMap = new ConcurrentNavigableMapNullSafe<>();
        testMap.put("a", 1);
        testMap.put("c", 3);
        // lowerEntry("c") should give the entry for "a"
        Entry<String, Integer> entry = testMap.lowerEntry("c");
        assertNotNull(entry);
        assertEquals("a", entry.getKey());
        assertEquals(1, entry.getValue());
        // Mutate the entry's value
        entry.setValue(99);
        // Verify that the underlying map reflects the mutation
        assertEquals(99, testMap.get("a"), "Map should reflect the mutated entry value");
    }

    @Test
    void lowerEntry_KeyTypeMismatch_IntegerMap_StringKey_ThrowsClassCastException() {
        ConcurrentNavigableMapNullSafe<Integer, String> intKeyMap = new ConcurrentNavigableMapNullSafe<>();
        intKeyMap.put(1, "one");
        intKeyMap.put(2, "two");
        intKeyMap.put(3, "three");
        // Use raw type to bypass compile‑time generic checks; the method will throw ClassCastException at runtime.
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMapNullSafe) intKeyMap).lowerEntry((Object) "stringKey"), "Supplying a String key to an Integer‑keyed map must throw ClassCastException");
    }

    @Test
    void lowerEntry_KeyTypeMismatch_StringMap_IntegerKey_ThrowsClassCastException() {
        ConcurrentNavigableMapNullSafe<String, Integer> strKeyMap = new ConcurrentNavigableMapNullSafe<>();
        strKeyMap.put("a", 1);
        strKeyMap.put("b", 2);
        strKeyMap.put("c", 3);
        // Use raw type to bypass compile‑time generic checks; the method will throw ClassCastException at runtime.
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMapNullSafe) strKeyMap).lowerEntry((Object) 42), "Supplying an Integer key to a String‑keyed map must throw ClassCastException");
    }

    /**
     * Convenience for building a map from var‑args entries.
     */
    @SafeVarargs
    private static <K, V> Map<K, V> mapOf(Entry<K, V>... entries) {
        Map<K, V> m = new LinkedHashMap<>();
        for (Entry<K, V> e : entries) {
            m.put(e.getKey(), e.getValue());
        }
        return m;
    }
}
