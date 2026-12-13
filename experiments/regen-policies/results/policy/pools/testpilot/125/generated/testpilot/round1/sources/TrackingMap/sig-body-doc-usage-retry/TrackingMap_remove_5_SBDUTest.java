package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.lang.reflect.Field;

public class TrackingMap_remove_5_SBDUTest {

    @Test
    public void testRemove() throws Exception {
        // Arrange: create a TrackingMap backed by a regular HashMap
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> map = new TrackingMap<>(backing);

        // Populate the map
        map.put("a", 1);
        map.put("b", 2);

        // Access a key so that it is recorded in the internal read‑keys set
        assertEquals(Integer.valueOf(1), map.get("a"));

        // Use reflection to obtain the private readKeys field
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);

        // Verify that the accessed key is indeed recorded
        assertTrue("readKeys should contain 'a' after get()", readKeys.contains("a"));
        assertFalse("readKeys should not contain 'b' before any access", readKeys.contains("b"));

        // Act: remove the accessed key
        Integer removedValue = map.remove("a");

        // Assert: remove returns the previous value
        assertEquals(Integer.valueOf(1), removedValue);
        // The key is no longer present in the map
        assertFalse("Map should no longer contain key 'a' after removal", map.containsKey("a"));
        // The key remains in the read‑keys set (TrackingMap does not purge read‑keys on removal)
        assertTrue("readKeys should still contain 'a' after removal", readKeys.contains("a"));

        // Act: attempt to remove a non‑existent key
        Integer missingRemoval = map.remove("c");

        // Assert: removal of a missing key returns null and does not affect readKeys
        assertNull("Removing a non‑existent key should return null", missingRemoval);
        // readKeys should still contain the previously read key 'a' and be unchanged
        assertTrue("readKeys should still contain 'a' after removing missing key", readKeys.contains("a"));
        assertEquals("readKeys size should remain unchanged", 1, readKeys.size());
    }
}
