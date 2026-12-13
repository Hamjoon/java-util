package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class MapUtilities_getOrThrow_2_SDTest {

    @Test
    public void testGetOrThrow() throws Exception {
        // Prepare a map with a present non‑null value and a present null value
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 42);
        map.put("nullValue", null);

        // 1. Key present with non‑null value → should return the value
        Integer nonNullResult = (Integer) MapUtilities.getOrThrow(map, "present", new IllegalArgumentException("key missing"));
        assertEquals(Integer.valueOf(42), nonNullResult);

        // 2. Key present with null value → should return null (no exception)
        Object nullResult = MapUtilities.getOrThrow(map, "nullValue", new IllegalStateException("key missing"));
        assertNull(nullResult);

        // 3. Key absent → should throw the supplied throwable
        try {
            MapUtilities.getOrThrow(map, "absent", new RuntimeException("key not found"));
            fail("Expected RuntimeException to be thrown for missing key");
        } catch (RuntimeException e) {
            assertEquals("key not found", e.getMessage());
        }
    }
}
