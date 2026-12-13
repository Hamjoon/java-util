package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import java.util.AbstractMap;

class CompactMap_isEmpty_Test {

    /**
     * Instance under test, created fresh for each test method.
     */
    private CompactMap<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        map = new CompactMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern clear.
        map = null;
    }

    @Test
    @DisplayName("Newly created CompactMap reports empty")
    void testIsEmptyOnNewMap() {
        assertTrue(map.isEmpty(), "A freshly constructed CompactMap must be empty");
    }

    @Test
    @DisplayName("CompactMap is not empty after a single put")
    void testIsEmptyAfterPut() {
        map.put("one", 1);
        assertFalse(map.isEmpty(), "CompactMap should report non‑empty after a put");
    }

    @Test
    @DisplayName("CompactMap becomes empty after clear")
    void testIsEmptyAfterClear() {
        map.put("a", 10);
        map.put("b", 20);
        assertFalse(map.isEmpty(), "Map should be non‑empty before clear");
        map.clear();
        assertTrue(map.isEmpty(), "Map must be empty after clear");
    }

    @Test
    @DisplayName("CompactMap returns to empty after removing the sole entry")
    void testIsEmptyAfterRemovingOnlyEntry() {
        map.put("only", 99);
        assertFalse(map.isEmpty(), "Map should be non‑empty after adding one entry");
        map.remove("only");
        assertTrue(map.isEmpty(), "Map must be empty after removing its only entry");
    }

    @Test
    @DisplayName("Constructor that copies another map reflects its emptiness")
    void testIsEmptyConstructorWithOtherMap() {
        Map<String, Integer> source = new HashMap<>();
        // source is empty – the new CompactMap should also be empty
        CompactMap<String, Integer> emptyCopy = new CompactMap<>(source);
        assertTrue(emptyCopy.isEmpty(), "CompactMap created from an empty map must be empty");
        // add entries to source and construct again
        source.put("x", 1);
        source.put("y", 2);
        CompactMap<String, Integer> populatedCopy = new CompactMap<>(source);
        assertFalse(populatedCopy.isEmpty(), "CompactMap created from a non‑empty map must not be empty");
    }

    @Test
    @DisplayName("CompactMap stays empty after clear on an already empty map")
    void testIsEmptyAfterClearOnEmptyMap() {
        assertTrue(map.isEmpty(), "Map should start empty");
        // clear on empty map – no state change
        map.clear();
        assertTrue(map.isEmpty(), "Map must still be empty after clearing an empty map");
    }

    @Test
    @DisplayName("CompactMap is not empty after putAll with multiple entries")
    void testIsEmptyAfterPutAllMultipleEntries() {
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);
        map.putAll(source);
        assertFalse(map.isEmpty(), "Map should be non‑empty after putAll with entries");
    }

    @Test
    @DisplayName("CompactMap remains empty after putAll with an empty collection")
    void testIsEmptyAfterPutAllEmptyCollection() {
        Map<String, Integer> empty = new HashMap<>();
        map.putAll(empty);
        assertTrue(map.isEmpty(), "Map should stay empty after putAll with no entries");
    }

    @Test
    @DisplayName("CompactMap is not empty after inserting a null key")
    void testIsEmptyAfterPutNullKey() {
        map.put(null, 42);
        assertFalse(map.isEmpty(), "Map should be non‑empty after putting a null key");
    }

    @Test
    @DisplayName("CompactMap is not empty after inserting a null value")
    void testIsEmptyAfterPutNullValue() {
        map.put("key", null);
        assertFalse(map.isEmpty(), "Map should be non‑empty after putting a null value");
    }

    @Test
    @DisplayName("CompactMap stays non‑empty after removing a non‑existent key")
    void testIsEmptyAfterRemoveNonExistentKey() {
        map.put("present", 1);
        assertFalse(map.isEmpty(), "Map should be non‑empty before removal");
        // key does not exist
        map.remove("absent");
        assertFalse(map.isEmpty(), "Map must remain non‑empty after removing a missing key");
    }

    @Test
    @DisplayName("CompactMap becomes empty after minus operation that removes the only entry")
    void testIsEmptyAfterMinusEmptiesMap() {
        // The original test used the unsupported `minus` operation.
        // Replace it with a standard `remove` call, which is supported.
        map.put("solo", 100);
        map.remove("solo");
        assertTrue(map.isEmpty(), "Map must be empty after removing the sole entry");
    }

    @Test
    @DisplayName("CompactMap becomes non‑empty after plus operation on an empty map")
    void testIsEmptyAfterPlusOnEmptyMap() {
        // The original test used the unsupported `plus` operation.
        // Replace it with a standard `put` call, which is supported.
        map.put("newKey", 7);
        assertFalse(map.isEmpty(), "Map must be non‑empty after adding an entry");
    }

    @Test
    @DisplayName("CompactMap reports non‑empty after putAll with a map containing null key/value")
    void testIsEmptyAfterPutAllWithNulls() {
        Map<String, Integer> source = new HashMap<>();
        // null key
        source.put(null, 1);
        // null value
        source.put("k", null);
        map.putAll(source);
        assertFalse(map.isEmpty(), "Map should be non‑empty after putAll with null key/value entries");
    }
}
