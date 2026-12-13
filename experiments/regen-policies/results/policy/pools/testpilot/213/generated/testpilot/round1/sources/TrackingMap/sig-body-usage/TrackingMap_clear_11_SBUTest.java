package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Set;

import static org.junit.Assert.*;

public class TrackingMap_clear_11_SBUTest {

    @Test
    public void testClear() throws Exception {
        // Arrange: create a TrackingMap with a backing HashMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("a", 1);
        map.put("b", 2);

        // Act: read a key so that the internal read‑keys collection is populated
        assertEquals(Integer.valueOf(1), map.get("a"));

        // Use reflection to obtain the private 'readKeys' field
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);

        // Verify that the read‑keys set contains the accessed key
        assertTrue("readKeys should contain the accessed key", readKeys.contains("a"));
        assertEquals("readKeys should contain exactly one key", 1, readKeys.size());

        // Act: clear the map
        map.clear();

        // Assert: the map is empty
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertEquals("Map size should be 0 after clear()", 0, map.size());

        // Assert: the internal read‑keys collection has been cleared as well
        Set<String> readKeysAfterClear = (Set<String>) readKeysField.get(map);
        assertTrue("readKeys should be empty after clear()", readKeysAfterClear.isEmpty());
    }
}
