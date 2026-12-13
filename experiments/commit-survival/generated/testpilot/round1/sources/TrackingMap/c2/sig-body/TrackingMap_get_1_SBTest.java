package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

public class TrackingMap_get_1_SBTest {

    @Test
    public void testGet() throws Exception {
        // Arrange: create a TrackingMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);

        // Act: retrieve an existing key
        Integer value = map.get("alpha");

        // Assert: the correct value is returned
        assertEquals(Integer.valueOf(1), value);

        // Use reflection to inspect the private readKeys collection
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);

        // The readKeys set should contain the accessed key
        assertTrue("readKeys should contain 'alpha' after get()", readKeys.contains("alpha"));

        // Act: retrieve a non‑existent key
        Integer missing = map.get("gamma");

        // Assert: null is returned for missing keys
        assertNull(missing);

        // The readKeys set should also contain the missing key after the call
        assertTrue("readKeys should contain 'gamma' after get()", readKeys.contains("gamma"));
    }
}
