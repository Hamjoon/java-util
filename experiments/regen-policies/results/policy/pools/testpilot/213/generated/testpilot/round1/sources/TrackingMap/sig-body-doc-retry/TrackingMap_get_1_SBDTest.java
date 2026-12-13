package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;
import java.util.HashMap;

public class TrackingMap_get_1_SBDTest {

    @Test
    public void testGet() throws Exception {
        // Arrange: create a TrackingMap and populate it
        // TrackingMap does not have a no‑arg constructor, so we wrap a regular HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("one", 1);
        map.put("two", 2);

        // Act: retrieve an existing key
        Integer value = map.get("one");

        // Assert: the correct value is returned
        assertEquals(Integer.valueOf(1), value);

        // Use reflection to access the private readKeys set
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);

        // The accessed key should be recorded
        assertTrue("readKeys should contain the accessed key 'one'", readKeys.contains("one"));

        // Act: retrieve a non‑existent key
        Integer missing = map.get("missing");

        // Assert: null is returned for missing key
        assertNull(missing);

        // The missing key should also be recorded as read
        assertTrue("readKeys should contain the accessed missing key 'missing'", readKeys.contains("missing"));
    }
}
