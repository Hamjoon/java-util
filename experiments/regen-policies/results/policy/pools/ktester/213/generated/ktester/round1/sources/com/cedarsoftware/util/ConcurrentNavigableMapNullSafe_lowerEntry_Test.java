package com.cedarsoftware.util;

import java.util.Map.Entry;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

class ConcurrentNavigableMapNullSafe_lowerEntry_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to aid GC – not strictly required
        map.clear();
    }

    /**
     * Provides test data for the “lowerEntry with non‑null key on non‑empty map” group.
     * The map is pre‑populated with four entries: a,b,c,d.
     */
    private static Stream<Arguments> nonNullKeyProvider() {
        return Stream.of(// key "c" → lower entry should be key "b"
        Arguments.of("c", "b", 2, "valueB"), // key "a" → smallest key → null
        Arguments.of("a", null, null, null), // key "bb" (between "b" and "c") → lower entry "b"
        Arguments.of("bb", "b", 2, "valueB"), // key "z" (greater than all) → last entry "d"
        Arguments.of("z", "d", 4, "valueD"));
    }

    /**
     * Provides test data for the “lowerEntry with incompatible key type” group.
     * The map holds {@code String} keys, so supplying an {@code Integer} should
     * cause a {@link ClassCastException} from the underlying {@link ConcurrentSkipListMap}.
     */
    private static Stream<Arguments> incompatibleKeyProvider() {
        return Stream.of(Arguments.of(123), Arguments.of(0), Arguments.of(-1));
    }

    @Test
    void lowerEntryOnEmptyMapReturnsNull() {
        assertNull(map.lowerEntry("anyKey"), "lowerEntry on an empty map should return null");
    }

    @Test
    void lowerEntryFindsGreatestKeyLessThanGivenKey() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // key exactly present – should return the entry for the immediate predecessor
        Entry<String, Integer> entryB = map.lowerEntry("b");
        assertNotNull(entryB);
        assertEquals("a", entryB.getKey());
        assertEquals(1, entryB.getValue());
        // key not present – should return the greatest key that is still less
        Entry<String, Integer> entryD = map.lowerEntry("d");
        assertNotNull(entryD);
        assertEquals("c", entryD.getKey());
        assertEquals(3, entryD.getValue());
        // smallest key – no lower entry
        assertNull(map.lowerEntry("a"), "lowerEntry for the smallest key should be null");
    }

    @Test
    void lowerEntryWithNullKeyTreatsNullAsLargest() {
        map.put("x", 10);
        map.put("y", 20);
        // null is considered the greatest key
        map.put(null, 99);
        // lowerEntry(null) should give the greatest non‑null key ("y")
        Entry<String, Integer> entry = map.lowerEntry(null);
        assertNotNull(entry);
        assertEquals("y", entry.getKey());
        assertEquals(20, entry.getValue());
        // When only a null key exists, lowerEntry(null) must be null
        map.clear();
        map.put(null, 5);
        assertNull(map.lowerEntry(null), "lowerEntry(null) should be null when null is the only key");
    }

    @Test
    void lowerEntryDoesNotExposeInternalMapEntry() {
        map.put("first", 1);
        map.put("second", 2);
        Entry<String, Integer> entry = map.lowerEntry("second");
        assertNotNull(entry);
        assertEquals("first", entry.getKey());
        assertEquals(1, entry.getValue());
        // Mutating the returned entry should affect the map (the wrapper forwards to the internal map)
        entry.setValue(42);
        assertEquals(42, map.get("first"));
    }

    @Test
    void lowerEntryWithComparatorOrdering() {
        // Use a reverse order comparator to verify that the method respects the map’s comparator
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>(java.util.Collections.reverseOrder());
        intMap.put(10, "ten");
        intMap.put(20, "twenty");
        intMap.put(30, "thirty");
        // In reverse order, the “greatest” key is the smallest number.
        // lowerEntry(20) should therefore return the entry for 30.
        Entry<Integer, String> entry = intMap.lowerEntry(20);
        assertNotNull(entry);
        assertEquals(30, entry.getKey());
        assertEquals("thirty", entry.getValue());
    }

    @ParameterizedTest(name = "[{index}] lowerEntry({0}) → expected key={1}")
    @MethodSource("nonNullKeyProvider")
    void lowerEntryWithNonNullKeyOnNonEmptyMap(String queryKey, String expectedKey, Integer expectedValueInt, String expectedValueString) {
        // Arrange – same map for every invocation
        map.clear();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.put("d", 4);
        // The following string puts were removed because the map is typed to hold Integer values.
        // Act
        Entry<String, Integer> result = map.lowerEntry(queryKey);
        // Assert
        if (expectedKey == null) {
            assertNull(result, "Expected null lowerEntry for key \"" + queryKey + "\"");
        } else {
            assertNotNull(result, "Expected a non‑null entry for key \"" + queryKey + "\"");
            assertEquals(expectedKey, result.getKey(), "lowerEntry returned wrong key for query \"" + queryKey + "\"");
            // The map stores Integer values (the last put for each key overwrote any previous values)
            assertEquals(expectedValueInt, result.getValue(), "lowerEntry returned wrong value for key \"" + expectedKey + "\"");
        }
    }

    @ParameterizedTest(name = "[{index}] lowerEntry(incompatible key {0}) throws ClassCastException")
    @MethodSource("incompatibleKeyProvider")
    void lowerEntryWithIncompatibleKeyThrowsClassCastException(Object badKey) {
        // Arrange – map with String keys only
        map.put("a", 1);
        map.put("b", 2);
        // Act & Assert
        assertThrows(ClassCastException.class, () -> map.lowerEntry((String) badKey), "Expected ClassCastException when using a key of type " + badKey.getClass().getSimpleName());
    }
}
