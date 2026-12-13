package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;
import java.util.HashMap;

/**
 * Tests the {@code clear()} method of {@link TrackingMap}.
 * The method should empty the underlying map and also clear the set of keys that have been read.
 */
public class TrackingMap_clear_11_SBTest {

    @Test
    public void testClear() throws Exception {
        // Arrange: create a map with a couple of entries and read one of them
        TrackingMap<String, String> map = new TrackingMap<>(new HashMap<>());
        map.put("first", "1");
        map.put("second", "2");
        // read a key – this should add the key to the internal read‑keys collection
        assertEquals("1", map.get("first"));

        // Use reflection to obtain the private readKeys field
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);
        // Verify that the read‑keys set contains exactly the key we accessed
        assertEquals(1, readKeys.size());
        assertTrue(readKeys.contains("first"));

        // Act: clear the map
        map.clear();

        // Assert: the map should be empty
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertEquals("Size should be 0 after clear()", 0, map.size());

        // The read‑keys collection should also be cleared
        @SuppressWarnings("unchecked")
        Set<String> readKeysAfterClear = (Set<String>) readKeysField.get(map);
        assertEquals("Read‑keys should be cleared", 0, readKeysAfterClear.size());
    }
}
