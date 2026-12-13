package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.lang.reflect.Field;

public class TrackingMap_get_1_SBUTest {

    @Test
    public void testGet() throws Exception {
        // Arrange: create a backing map with known entries
        Map<String, Integer> backing = new HashMap<>();
        backing.put("one", 1);
        backing.put("two", 2);
        TrackingMap<String, Integer> tracker = new TrackingMap<>(backing);

        // Act: retrieve an existing key
        Integer valueOne = tracker.get("one");
        // Act: retrieve a non‑existing key
        Integer valueMissing = tracker.get("missing");

        // Assert: values are as expected
        assertEquals(Integer.valueOf(1), valueOne);
        assertNull(valueMissing);

        // Use reflection to access the private readKeys set
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(tracker);

        // Assert: both accessed keys are recorded, even the missing one
        assertTrue("readKeys should contain 'one'", readKeys.contains("one"));
        assertTrue("readKeys should contain 'missing'", readKeys.contains("missing"));
        // No other keys should be present
        assertEquals(2, readKeys.size());
    }
}
