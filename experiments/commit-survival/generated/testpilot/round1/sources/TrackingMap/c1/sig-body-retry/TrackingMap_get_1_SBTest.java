package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;
import java.util.HashMap;

public class TrackingMap_get_1_SBTest {

    @Test
    public void testGet() throws Exception {
        // Arrange: create a TrackingMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("one", 1);
        map.put("two", 2);

        // Act: retrieve an existing key
        Integer value = map.get("one");

        // Assert: the returned value is correct
        assertEquals(Integer.valueOf(1), value);

        // Use reflection to inspect the private readKeys collection
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);

        // The readKeys set must contain the key we just accessed
        assertTrue("readKeys should contain the accessed key", readKeys.contains("one"));

        // Act: retrieve a non‑existent key
        Integer missing = map.get("missing");

        // Assert: the result is null and the missing key is still recorded
        assertNull(missing);
        assertTrue("readKeys should contain the missing key after get", readKeys.contains("missing"));
    }
}
