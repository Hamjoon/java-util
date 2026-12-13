package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;

/**
 * Tests the {@link TrackingMap#clear()} method.
 */
public class TrackingMap_clear_11_SUTest {

    @Test
    public void testClear() {
        // Arrange: create a map with a few entries.
        // TrackingMap does not have a no‑arg constructor, so we wrap a regular HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Pre‑condition checks
        assertEquals("Map should contain three entries before clear", 3, map.size());
        assertFalse("Map should not be empty before clear", map.isEmpty());
        assertTrue("Map should contain key \"two\" before clear", map.containsKey("two"));
        assertEquals("Value for key \"three\" should be 3 before clear",
                     Integer.valueOf(3), map.get("three"));

        // Act: clear the map
        map.clear();

        // Assert: map is empty and all previous entries are gone
        assertEquals("Map size should be zero after clear", 0, map.size());
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertFalse("Map should not contain any previous key after clear", map.containsKey("one"));
        assertNull("Getting a previous key should return null after clear", map.get("two"));

        // Act again: clear an already empty map (should be a no‑op and not throw)
        map.clear();

        // Assert: still empty and size remains zero
        assertEquals("Map size should remain zero after clearing an empty map", 0, map.size());
        assertTrue("Map should still be empty after clearing an empty map", map.isEmpty());
    }
}
