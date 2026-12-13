package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

@DisplayName("TrackingMap.remove(Object) Tests")
class TrackingMap_remove_Test {

    private TrackingMap<String, String> trackingMap;

    private Map<String, String> backingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh backing map and TrackingMap instance
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no cross‑test contamination
        trackingMap = null;
        backingMap = null;
    }

    @Test
    @DisplayName("remove existing key returns previous value and updates tracking")
    void removeExistingKey() {
        // GIVEN
        trackingMap.put("a", "alpha");
        trackingMap.put("b", "beta");
        // Access key "a" so it is recorded in readKeys
        assertEquals("alpha", trackingMap.get("a"));
        assertTrue(trackingMap.keysUsed().contains("a"));
        // WHEN
        String removed = trackingMap.remove("a");
        // THEN
        assertEquals("alpha", removed, "remove should return the previous value");
        assertFalse(trackingMap.containsKey("a"), "key should no longer be present in the map");
        assertFalse(trackingMap.keysUsed().contains("a"), "key should be removed from the tracking set");
        assertEquals(1, trackingMap.size(), "size should reflect the remaining entry");
    }

    @Test
    @DisplayName("remove non‑existent key returns null and does not affect tracking")
    void removeNonExistentKey() {
        // GIVEN
        trackingMap.put("x", "xray");
        assertEquals(1, trackingMap.size());
        // WHEN
        // "y" was never added nor accessed
        String removed = trackingMap.remove("y");
        // THEN
        assertNull(removed, "remove should return null for a missing key");
        assertEquals(1, trackingMap.size(), "size should remain unchanged");
        assertTrue(trackingMap.keysUsed().isEmpty(), "no keys should be tracked after removing a non‑existent key");
    }

    @Test
    @DisplayName("remove key that was only accessed via containsKey")
    void removeKeyAccessedThroughContainsKey() {
        // GIVEN
        trackingMap.put("c", "charlie");
        assertTrue(trackingMap.containsKey("c"));
        assertTrue(trackingMap.keysUsed().contains("c"));
        // WHEN
        String removed = trackingMap.remove("c");
        // THEN
        assertEquals("charlie", removed);
        assertFalse(trackingMap.containsKey("c"));
        assertFalse(trackingMap.keysUsed().contains("c"));
        assertEquals(0, trackingMap.size());
    }

    @Test
    @DisplayName("remove null key behaves like a normal map")
    void removeNullKey() {
        // GIVEN
        trackingMap.put(null, "nullValue");
        trackingMap.put("p", "present");
        // Access the null key to ensure it is tracked
        assertEquals("nullValue", trackingMap.get(null));
        assertTrue(trackingMap.keysUsed().contains(null));
        // WHEN
        String removed = trackingMap.remove(null);
        // THEN
        assertEquals("nullValue", removed);
        assertFalse(trackingMap.containsKey(null));
        assertFalse(trackingMap.keysUsed().contains(null));
        assertEquals(1, trackingMap.size());
        assertTrue(trackingMap.containsKey("p"));
    }

    @Test
    @DisplayName("remove key present only in internalMap (no prior read tracking)")
    void removeKeyOnlyInInternalMap() {
        // GIVEN: put a key but never read it
        trackingMap.put("b", "valueB");
        assertTrue(trackingMap.containsKey("b"));
        assertFalse(trackingMap.keysUsed().contains("b"), "key should not be in readKeys before removal");
        // WHEN
        String removed = trackingMap.remove("b");
        // THEN
        assertEquals("valueB", removed, "remove should return the associated value");
        assertFalse(trackingMap.containsKey("b"), "key must be removed from the internal map");
        assertFalse(trackingMap.keysUsed().contains("b"), "readKeys must remain unchanged (still does not contain the key)");
        assertEquals(0, trackingMap.size(), "map should be empty after removal");
    }

    @Test
    @DisplayName("remove key present only in readKeys (accessed via get that returned null)")
    void removeKeyOnlyInReadKeys() {
        // GIVEN: access a non‑existent key to populate readKeys
        assertNull(trackingMap.get("c"), "get on missing key should return null");
        assertTrue(trackingMap.keysUsed().contains("c"), "key should be recorded in readKeys after get");
        // Ensure internal map truly lacks the key
        assertFalse(trackingMap.containsKey("c"));
        // WHEN
        String removed = trackingMap.remove("c");
        // THEN
        assertNull(removed, "remove should return null because the key was never in the map");
        assertFalse(trackingMap.keysUsed().contains("c"), "key must be removed from readKeys");
        assertEquals(0, trackingMap.size(), "size remains zero");
    }

    @Test
    @DisplayName("remove key of incompatible type does not affect map")
    void removeIncompatibleKeyType() {
        // GIVEN
        trackingMap.put("x", "ex");
        trackingMap.put("y", "why");
        assertEquals(2, trackingMap.size());
        assertTrue(trackingMap.keysUsed().isEmpty(), "no keys have been read yet");
        // WHEN: attempt to remove an Integer key
        // autoboxed Integer
        String removed = trackingMap.remove(123);
        // THEN
        assertNull(removed, "remove should return null for a key of wrong type");
        assertEquals(2, trackingMap.size(), "map size must stay unchanged");
        assertTrue(trackingMap.containsKey("x"));
        assertTrue(trackingMap.containsKey("y"));
        assertTrue(trackingMap.keysUsed().isEmpty(), "readKeys must stay unchanged");
    }

    @Test
    @DisplayName("remove from an empty TrackingMap returns null and leaves map empty")
    void removeFromEmptyMap() {
        // GIVEN: freshly created map (setupBeforeEach already gives us an empty map)
        // WHEN
        String removed = trackingMap.remove("any");
        // THEN
        assertNull(removed, "remove on empty map should return null");
        assertEquals(0, trackingMap.size(), "map should remain empty");
        assertTrue(trackingMap.keysUsed().isEmpty(), "no read keys should be present");
    }

    @Test
    @DisplayName("remove null key when internalMap (TreeMap) disallows null -> NullPointerException")
    void removeNullKeyFromTreeMapThrowsNPE() {
        // GIVEN: a TreeMap does not permit null keys
        Map<String, String> treeMap = new TreeMap<>();
        TrackingMap<String, String> tm = new TrackingMap<>(treeMap);
        // Populate with a non‑null entry to ensure the map is not empty
        tm.put("a", "alpha");
        assertEquals(1, tm.size());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> tm.remove(null), "TreeMap.remove(null) should throw NullPointerException");
        // Verify that readKeys were *not* cleared for the null key (it was never added)
        assertTrue(tm.keysUsed().isEmpty(), "readKeys should remain unchanged after exception");
        assertEquals(1, tm.size(), "map content must stay unchanged after exception");
    }
}
