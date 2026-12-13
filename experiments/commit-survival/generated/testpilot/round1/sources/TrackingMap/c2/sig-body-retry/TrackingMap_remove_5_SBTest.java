package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Set;

import static org.junit.Assert.*;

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
        Set<Object> readKeys = (Set<Object>) readKeysField.get(map);

        // Act: read a key so it appears in readKeys
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertTrue("readKeys should contain 'a' after get()", readKeys.contains("a"));
        assertFalse("readKeys should not contain 'b' (never read)", readKeys.contains("b"));

        // Remove the key that is present in both the map and readKeys
        Integer removedValue = map.remove("a");

        // Assert: remove returns the correct value
        assertEquals(Integer.valueOf(1), removedValue);
        // The key should no longer be present in the map
        assertFalse("Map should no longer contain key 'a' after removal", map.containsKey("a"));
        // TrackingMap does **not** purge the key from readKeys on removal, so it should still be there
        assertTrue("readKeys should still contain 'a' after removal (implementation detail)", readKeys.contains("a"));
        // 'b' should still not be present because it was never read
        assertFalse("readKeys should still not contain 'b'", readKeys.contains("b"));

        // Remove a key that does not exist
        Integer nonExistentRemoval = map.remove("c");
        // Should return null
        assertNull("Removing a non‑existent key should return null", nonExistentRemoval);
        // readKeys should remain unchanged (still contains only the key that was read)
        assertTrue("readKeys should still contain 'a' after attempting to remove a non‑existent key", readKeys.contains("a"));
        assertFalse("readKeys should still not contain 'b'", readKeys.contains("b"));
        assertEquals("readKeys should contain exactly one element", 1, readKeys.size());
    }
}
