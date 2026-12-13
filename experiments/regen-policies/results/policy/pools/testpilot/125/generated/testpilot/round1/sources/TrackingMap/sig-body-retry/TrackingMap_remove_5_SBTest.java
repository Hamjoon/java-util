package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Set;
import java.lang.reflect.Field;

public class TrackingMap_remove_5_SBTest {

    @Test
    public void testRemove() throws Exception {
        // Arrange: create a TrackingMap with a backing HashMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("a", 1);
        map.put("b", 2);

        // Access the private readKeys field via reflection
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);

        // Act: read a key to ensure it is tracked
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertTrue("readKeys should contain 'a' after get()", readKeys.contains("a"));

        // Act: remove the tracked key
        Integer removedValue = map.remove("a");

        // Assert: remove returns the previous value
        assertEquals(Integer.valueOf(1), removedValue);
        // Assert: the key is no longer in the map
        assertFalse("Map should no longer contain key 'a' after removal", map.containsKey("a"));
        // Assert: the key is *still* present in readKeys because readKeys tracks reads, not removals
        assertTrue("readKeys should still contain 'a' after removal (it was read earlier)", readKeys.contains("a"));

        // Act: remove a non‑existent key
        Integer nonExistentRemoval = map.remove("c");

        // Assert: removal of a missing key returns null and does not affect readKeys
        assertNull("Removing a non‑existent key should return null", nonExistentRemoval);
        // readKeys should still contain the key that was read earlier
        assertTrue("readKeys should still contain 'a' after attempting to remove a non‑existent key", readKeys.contains("a"));
        // No new keys should have been added to readKeys
        assertEquals("readKeys should contain exactly one entry", 1, readKeys.size());
    }
}
