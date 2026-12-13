package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Stream;

class CompactMap_get_Test {

    private CompactMap<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        map = new CompactMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        map = null;
    }

    private static Stream<Arguments> emptyMapProvider() {
        return Stream.of(Arguments.of("anyKey", null, "Empty map – any non‑null key returns null"), Arguments.of(null, null, "Empty map – null key returns null"));
    }

    private static Stream<Arguments> singleEntryProvider() {
        return Stream.of(// after inserting ("alpha" → "A")
        Arguments.of("alpha", "A", "Single entry – existing key returns its value", (Consumer<CompactMap<String, Object>>) m -> m.put("alpha", "A")), // after inserting ("alpha" → "A") – query non‑existent key
        Arguments.of("beta", null, "Single entry – non‑existent key returns null", (Consumer<CompactMap<String, Object>>) m -> m.put("alpha", "A")), // only entry has null key, query null
        Arguments.of(null, "NULL_VAL", "Single entry – null key returns associated value", (Consumer<CompactMap<String, Object>>) m -> m.put(null, "NULL_VAL")), // stored null key, query different key returns null
        Arguments.of("alpha", null, "Single entry – stored null key, query different key returns null", (Consumer<CompactMap<String, Object>>) m -> m.put(null, "NULL_VAL")), // stored non‑null key, query null returns null
        Arguments.of(null, null, "Single entry – stored non‑null key, query null returns null", (Consumer<CompactMap<String, Object>>) m -> m.put("gamma", "G")));
    }

    private static Stream<Arguments> arrayRepresentationProvider() {
        // common setup for the three normal entries
        Consumer<CompactMap<String, Object>> baseSetup = m -> {
            m.put("one", 1);
            m.put("two", 2);
            m.put("three", 3);
        };
        // same base plus a null key entry
        Consumer<CompactMap<String, Object>> withNullKeySetup = m -> {
            baseSetup.accept(m);
            m.put(null, "NULL_VAL");
        };
        return Stream.of(Arguments.of("one", 1, "Array – first element retrieved", baseSetup), Arguments.of("two", 2, "Array – middle element retrieved", baseSetup), Arguments.of("three", 3, "Array – last element retrieved", baseSetup), Arguments.of("missing", null, "Array – unknown key returns null", baseSetup), Arguments.of(null, "NULL_VAL", "Array – null key among others returns its value", withNullKeySetup));
    }

    private static Stream<Arguments> mapRepresentationProvider() {
        Consumer<CompactMap<String, Object>> manyEntriesSetup = m -> {
            // 81 distinct entries to trigger delegate Map storage
            for (int i = 0; i < 81; i++) {
                m.put("key" + i, "value" + i);
            }
            // add a null‑key entry as well
            m.put(null, "nullKeyValue");
        };
        return Stream.of(Arguments.of("key50", "value50", "Map – middle key retrieved correctly after conversion", manyEntriesSetup), Arguments.of("key99", "value99", "Map – near‑end key retrieved correctly after conversion", manyEntriesSetup), Arguments.of("absent", null, "Map – missing key returns null", manyEntriesSetup), Arguments.of(null, "nullKeyValue", "Map – null key still supported after conversion", manyEntriesSetup));
    }

    /**
     * Verify that {@code get} returns {@code null} for an empty CompactMap.
     */
    @Test
    void get_returnsNullWhenEmpty() {
        assertNull(map.get("anyKey"), "Getting any key from an empty map should return null");
    }

    /**
     * Verify that a single entry stored in the map can be retrieved.
     * This exercises the “single entry” internal representation.
     */
    @Test
    void get_returnsValueForSingleEntry() {
        map.put("one", 1);
        assertEquals(1, map.get("one"), "Should retrieve the value for the only entry");
        assertNull(map.get("missing"), "Missing key should still return null");
    }

    /**
     * Verify that {@code get} works when the map holds two entries,
     * which forces CompactMap to use its internal {@code Object[]} storage
     * (size is between 2 and {@code compactSize()}).
     */
    @Test
    void get_returnsCorrectValueWhenUsingObjectArrayStorage() {
        map.put("first", 10);
        map.put("second", 20);
        assertEquals(10, map.get("first"), "Should retrieve first value from array storage");
        assertEquals(20, map.get("second"), "Should retrieve second value from array storage");
        assertNull(map.get("unknown"), "Unknown key should return null");
    }

    /**
     * Verify that {@code get} works when the map exceeds {@code compactSize()}
     * and therefore delegates to an underlying {@code Map} implementation.
     * The default {@code compactSize()} is 80, so we insert 81 entries.
     */
    @Test
    void get_returnsCorrectValueWhenUsingDelegateMapStorage() {
        // Fill the map with 81 distinct entries
        for (int i = 0; i < 81; i++) {
            map.put("key" + i, i);
        }
        // Spot‑check a few values
        assertEquals(0, map.get("key0"));
        assertEquals(40, map.get("key40"));
        assertEquals(80, map.get("key80"));
        // Verify a missing key still returns null
        assertNull(map.get("nonexistent"));
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("emptyMapProvider")
    void get_emptyMap(String key, Object expected, String description) {
        // No setup – the map is freshly created and therefore empty.
        assertEquals(expected, map.get(key), description);
    }

//     @ParameterizedTest(name = "{3}")
//     @MethodSource("singleEntryProvider")
//     void get_singleEntry(String key, Object expected, String description, Consumer<CompactMap<String, Object>> setup) {
//         // Arrange – create the single‑entry state.
//         setup.accept(map);
//         // Act & Assert
//         assertEquals(expected, map.get(key), description);
//     }

//     @ParameterizedTest(name = "{3}")
//     @MethodSource("arrayRepresentationProvider")
//     void get_arrayRepresentation(String key, Object expected, String description, Consumer<CompactMap<String, Object>> setup) {
//         // Arrange – force the map into its Object[] storage (3 entries).
//         setup.accept(map);
//         // Act & Assert
//         assertEquals(expected, map.get(key), description);
//     }

//     @ParameterizedTest(name = "{3}")
//     @MethodSource("mapRepresentationProvider")
//     void get_mapRepresentation(String key, Object expected, String description, Consumer<CompactMap<String, Object>> setup) {
//         // Arrange – populate >compactSize entries (default compactSize = 80).
//         setup.accept(map);
//         // Act & Assert
//         assertEquals(expected, map.get(key), description);
//     }

//     @Test
//     void get_caseSensitiveComparison() {
//         // Default CompactMap is case‑sensitive.
//         map.put("Case", "value");
//         assertEquals("value", map.get("Case"), "Case‑sensitive map – exact case matches");
//         assertNull(map.get("case"), "Case‑sensitive map – different case must not match");
//     }

//     @Test
//     void get_complexObjectValue() {
//         Map<String, String> complex = new HashMap<>();
//         complex.put("inner", "data");
//         map.put("objKey", complex);
//         Object retrieved = map.get("objKey");
//         assertTrue(retrieved instanceof Map, "Retrieved value should be a Map");
//         assertEquals(complex, retrieved, "Complex object should be equal to the stored one");
//     }

//     @Test
//     void get_listValue() {
//         List<Integer> list = Arrays.asList(1, 2, 3);
//         map.put("listKey", list);
//         Object retrieved = map.get("listKey");
//         assertTrue(retrieved instanceof List, "Retrieved value should be a List");
//         assertEquals(list, retrieved, "List value should be equal to the stored list");
//     }
}