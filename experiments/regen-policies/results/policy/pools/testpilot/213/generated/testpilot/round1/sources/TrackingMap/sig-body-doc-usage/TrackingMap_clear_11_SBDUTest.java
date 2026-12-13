package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.lang.reflect.Field;

/**
 * Tests the {@link TrackingMap#clear()} method.
 * Verifies that both the underlying map and the internal set of accessed keys are emptied.
 */
public class TrackingMap_clear_11_SBDUTest {

    @Test
    public void testClear() throws Exception {
        // Arrange: create a TrackingMap backed by a regular HashMap
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> map = new TrackingMap<>(backing);

        // Populate the map
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Map should contain three entries before clear", 3, map.size());

        // Access a couple of keys to populate the internal read‑keys set
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        // At this point the internal readKeys set should contain "one" and "two"

        // Use reflection to obtain the private readKeys field
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);
        assertNotNull("readKeys set should not be null after accesses", readKeys);
        assertEquals("readKeys should contain two accessed keys", 2, readKeys.size());
        assertTrue("readKeys should contain key 'one'", readKeys.contains("one"));
        assertTrue("readKeys should contain key 'two'", readKeys.contains("two"));

        // Act: clear the map
        map.clear();

        // Assert: the underlying map is empty
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertEquals("Map size should be zero after clear()", 0, map.size());

        // Assert: the internal readKeys set has been cleared as well
        Set<String> readKeysAfterClear = (Set<String>) readKeysField.get(map);
        assertNotNull("readKeys set should still exist after clear()", readKeysAfterClear);
        assertTrue("readKeys should be empty after clear()", readKeysAfterClear.isEmpty());
    }
}
