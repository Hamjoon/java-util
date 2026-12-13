package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class TrackingMap_get_1_SBTest {

    @Test
    public void testGet() throws Exception {
        // Arrange – create a TrackingMap backed by a regular HashMap and populate it
        Map<String, Integer> backingMap = new HashMap<>();
        TrackingMap<String, Integer> map = new TrackingMap<>(backingMap);
        map.put("x", 42);
        map.put("y", 99);

        // Act – retrieve an existing key and a missing key
        Integer existing = map.get("x");
        Integer missing = map.get("z");

        // Assert – verify returned values
        assertEquals(Integer.valueOf(42), existing);
        assertNull(missing);

        // Use reflection to inspect the private readKeys collection
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);

        // Verify that the keys accessed via get() are recorded
        assertTrue("readKeys should contain 'x'", readKeys.contains("x"));
        assertTrue("readKeys should contain 'z' (missing key)", readKeys.contains("z"));
        // Verify that a key never accessed is not recorded
        assertFalse("readKeys should not contain 'y'", readKeys.contains("y"));
    }
}
