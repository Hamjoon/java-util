package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class TrackingMap_get_1_SBDUTest {

    @Test
    public void testGet() throws Exception {
        // Arrange: create a backing map with a known entry
        Map<String, Integer> backing = new HashMap<>();
        backing.put("one", 1);
        backing.put("two", 2);
        TrackingMap<String, Integer> tracker = new TrackingMap<>(backing);

        // Act: retrieve an existing key
        Integer value = tracker.get("one");

        // Assert: the correct value is returned
        assertEquals(Integer.valueOf(1), value);

        // Use reflection to obtain the private readKeys set
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(tracker);

        // The accessed key should be recorded
        assertTrue("readKeys should contain the accessed key 'one'", readKeys.contains("one"));

        // Act: retrieve a non‑existent key
        Integer missing = tracker.get("missing");

        // Assert: null is returned for missing key
        assertNull(missing);

        // The missing key should also be recorded as accessed
        assertTrue("readKeys should contain the accessed missing key 'missing'", readKeys.contains("missing"));
    }
}
