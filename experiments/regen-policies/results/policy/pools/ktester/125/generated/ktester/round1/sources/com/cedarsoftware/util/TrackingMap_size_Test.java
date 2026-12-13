package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class TrackingMap_size_Test {

    /**
     * Backing map used for the {@link TrackingMap} under test.
     */
    private Map<String, String> backingMap;

    /**
     * The {@link TrackingMap} instance exercised by the test methods.
     */
    private TrackingMap<String, String> trackingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Use a plain HashMap as the underlying map – it is sufficient for size‑related tests.
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help garbage collection; not strictly required.
        trackingMap = null;
        backingMap = null;
    }

    @Test
    void sizeInitiallyZero() {
        assertEquals(0, trackingMap.size(), "A newly constructed TrackingMap should report size 0");
        assertTrue(trackingMap.isEmpty(), "A newly constructed TrackingMap should be empty");
    }

    @Test
    void sizeAfterPuts() {
        trackingMap.put("a", "alpha");
        trackingMap.put("b", "bravo");
        trackingMap.put("c", "charlie");
        assertEquals(3, trackingMap.size(), "Size should reflect the number of put entries");
        assertFalse(trackingMap.isEmpty(), "Map should not be empty after puts");
    }

    @Test
    void sizeAfterRemove() {
        trackingMap.put("x", "xray");
        trackingMap.put("y", "yankee");
        trackingMap.put("z", "zulu");
        assertEquals(3, trackingMap.size(), "Pre‑condition: map should contain three entries");
        trackingMap.remove("y");
        assertEquals(2, trackingMap.size(), "Size should decrement after a successful remove");
        assertFalse(trackingMap.containsKey("y"), "Removed key should no longer be present");
    }

    @Test
    void sizeAfterExpungeUnusedWhenNoKeyAccessed() {
        trackingMap.put("first", "1");
        trackingMap.put("second", "2");
        trackingMap.put("third", "3");
        // No get/containsKey calls – all keys are considered unused.
        trackingMap.expungeUnused();
        assertEquals(0, trackingMap.size(), "All entries should be removed after expungeUnused when none were accessed");
        assertTrue(trackingMap.isEmpty(), "Map should be empty after expungeUnused removes all entries");
    }

    @Test
    void sizeAfterExpungeUnusedWhenSomeKeysAccessed() {
        trackingMap.put("apple", "red");
        trackingMap.put("banana", "yellow");
        trackingMap.put("cherry", "dark red");
        // Access two of the three keys.
        trackingMap.get("apple");
        trackingMap.containsKey("banana");
        trackingMap.expungeUnused();
        assertEquals(2, trackingMap.size(), "Only accessed keys should remain after expungeUnused");
        assertTrue(trackingMap.containsKey("apple"));
        assertTrue(trackingMap.containsKey("banana"));
        assertFalse(trackingMap.containsKey("cherry"));
    }

    @Test
    void sizeReflectsNullValues() {
        // Null values are still entries in the map.
        trackingMap.put("nullKey", null);
        trackingMap.put("nonNullKey", "value");
        assertEquals(2, trackingMap.size(), "Entries with null values still count toward size");
    }

    /**
     * sizeAfterClear – after populating the map, clear it and verify size is 0.
     */
    @Test
    void sizeAfterClear() {
        trackingMap.put("k1", "v1");
        trackingMap.put("k2", "v2");
        trackingMap.put("k3", "v3");
        assertEquals(3, trackingMap.size(), "Pre‑condition: map should have 3 entries");
        trackingMap.clear();
        assertEquals(0, trackingMap.size(), "Size should be 0 after clear()");
        assertTrue(trackingMap.isEmpty(), "Map should be empty after clear()");
    }

    /**
     * sizeAfterPutAll – putAll from a source map containing four entries.
     */
    @Test
    void sizeAfterPutAll() {
        Map<String, String> source = new HashMap<>();
        source.put("a", "1");
        source.put("b", "2");
        source.put("c", "3");
        source.put("d", "4");
        trackingMap.putAll(source);
        assertEquals(4, trackingMap.size(), "Size should reflect number of entries after putAll()");
        assertTrue(trackingMap.keySet().containsAll(source.keySet()));
    }

    /**
     * sizeAfterPutDuplicateKey – inserting the same key twice does not increase size.
     */
    @Test
    void sizeAfterPutDuplicateKey() {
        trackingMap.put("dup", "first");
        assertEquals(1, trackingMap.size(), "After first put, size should be 1");
        // replace value
        trackingMap.put("dup", "second");
        assertEquals(1, trackingMap.size(), "Size should remain 1 after putting duplicate key");
        assertEquals("second", trackingMap.get("dup"), "Value should be replaced with the second put");
    }

    /**
     * sizeAfterPutNullKey – HashMap permits null keys; size should count it.
     */
    @Test
    void sizeAfterPutNullKey() {
        trackingMap.put(null, "nullKeyValue");
        assertEquals(1, trackingMap.size(), "Size should be 1 after inserting a null key");
        assertTrue(trackingMap.containsKey(null), "Map should contain the null key");
        assertEquals("nullKeyValue", trackingMap.get(null));
    }

    /**
     * sizeAfterRemoveNonExistingKey – removing a non‑existent key leaves size unchanged.
     */
    @Test
    void sizeAfterRemoveNonExistingKey() {
        trackingMap.put("one", "1");
        trackingMap.put("two", "2");
        assertEquals(2, trackingMap.size(), "Pre‑condition: map has 2 entries");
        trackingMap.remove("nonexistent");
        assertEquals(2, trackingMap.size(), "Size should stay unchanged when removing a missing key");
    }

    /**
     * sizeAfterPutAllWithOverlap – overlapping keys are replaced, not duplicated.
     */
    @Test
    void sizeAfterPutAllWithOverlap() {
        // Initial map with two entries
        trackingMap.put("k1", "v1");
        trackingMap.put("k2", "v2");
        // Source map with three entries, one overlapping key (k2)
        Map<String, String> source = new HashMap<>();
        // overlap
        source.put("k2", "newV2");
        source.put("k3", "v3");
        source.put("k4", "v4");
        trackingMap.putAll(source);
        // Expected distinct keys: k1, k2, k3, k4 => size 4
        assertEquals(4, trackingMap.size(), "Size should reflect distinct keys after overlapping putAll");
        assertEquals("newV2", trackingMap.get("k2"), "Overlapping key should have its value replaced");
    }

    /**
     * sizeAfterEntrySetRemove – remove an entry via the iterator returned by entrySet().
     */
    @Test
    void sizeAfterEntrySetRemove() {
        trackingMap.put("a", "1");
        trackingMap.put("b", "2");
        trackingMap.put("c", "3");
        assertEquals(3, trackingMap.size(), "Pre‑condition: map has 3 entries");
        Iterator<Map.Entry<String, String>> it = trackingMap.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            if ("b".equals(e.getKey())) {
                // remove entry for key "b"
                it.remove();
                break;
            }
        }
        assertEquals(2, trackingMap.size(), "Size should decrement after entrySet iterator.remove()");
        assertFalse(trackingMap.containsKey("b"));
    }

    /**
     * sizeAfterKeySetRemove – remove a key via the collection returned by keySet().
     */
    @Test
    void sizeAfterKeySetRemove() {
        trackingMap.put("x", "X");
        trackingMap.put("y", "Y");
        assertEquals(2, trackingMap.size(), "Pre‑condition: map has 2 entries");
        boolean removed = trackingMap.keySet().remove("x");
        assertTrue(removed, "keySet().remove() should return true for existing key");
        assertEquals(1, trackingMap.size(), "Size should reflect removal via keySet");
        assertFalse(trackingMap.containsKey("x"));
    }

    /**
     * sizeAfterValuesRemove – remove a value via the collection returned by values().
     */
    @Test
    void sizeAfterValuesRemove() {
        trackingMap.put("k1", "val");
        // duplicate value
        trackingMap.put("k2", "val");
        trackingMap.put("k3", "other");
        assertEquals(3, trackingMap.size(), "Pre‑condition: map has 3 entries");
        // Remove a single occurrence of "val"
        boolean removed = trackingMap.values().remove("val");
        assertTrue(removed, "values().remove() should remove one mapping with the given value");
        // One of the two "val" entries should remain
        assertEquals(2, trackingMap.size(), "Size should decrement by one after values().remove()");
    }

    /**
     * sizeAfterMultipleClears – calling clear() repeatedly should keep size at 0.
     */
    @Test
    void sizeAfterMultipleClears() {
        trackingMap.put("a", "1");
        trackingMap.put("b", "2");
        assertEquals(2, trackingMap.size(), "Pre‑condition: map has 2 entries");
        trackingMap.clear();
        assertEquals(0, trackingMap.size(), "Size should be 0 after first clear()");
        // second clear on already‑empty map
        trackingMap.clear();
        assertEquals(0, trackingMap.size(), "Size should remain 0 after second clear()");
    }

    /**
     * sizeWhenInternalMapNull – simulate a corrupted instance where internalMap is null.
     */
    @Test
    void sizeWhenInternalMapNull() throws Exception {
        // Use reflection to nullify the private internalMap field
        Field internalMapField = TrackingMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(trackingMap, null);
        // Expect a NullPointerException when size() is invoked
        assertThrows(NullPointerException.class, trackingMap::size, "Calling size() with a null internalMap should throw NullPointerException");
    }
}
