package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import java.util.Set;

public class TrackingMap_remove_5_SBTest {

    @Test
    public void testRemove() throws Exception {
        // Arrange: create a TrackingMap with two entries
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> map = new TrackingMap<>(backing);
        map.put("alpha", 10);
        map.put("beta", 20);

        // Use reflection to obtain the private readKeys set
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Object> readKeys = (Set<Object>) readKeysField.get(map);

        // Ensure readKeys is initially empty
        assertTrue("readKeys should start empty", readKeys.isEmpty());

        // Act: read a key to populate readKeys
        Integer val = map.get("alpha");
        assertEquals(Integer.valueOf(10), val);
        assertTrue("readKeys should contain 'alpha' after get()", readKeys.contains("alpha"));

        // Act: remove the key that was read
        Integer removed = map.remove("alpha");

        // Assert: remove returns the correct value
        assertEquals(Integer.valueOf(10), removed);
        // The key should no longer be present in the map
        assertFalse("Map should no longer contain 'alpha' after removal", map.containsKey("alpha"));
        // The key remains in readKeys (TrackingMap tracks reads even after removal)
        assertTrue("readKeys should still contain 'alpha' after removal", readKeys.contains("alpha"));

        // Act: remove a key that was never present
        Integer missing = map.remove("gamma");

        // Assert: removing a non‑existent key returns null and does not affect readKeys
        assertNull("Removing a non‑existent key should return null", missing);
        // readKeys should still contain the previously read key
        assertTrue("readKeys should still contain 'alpha' after removing missing key", readKeys.contains("alpha"));
        // No new keys should have been added
        assertEquals("readKeys should contain exactly one entry", 1, readKeys.size());
    }
}
