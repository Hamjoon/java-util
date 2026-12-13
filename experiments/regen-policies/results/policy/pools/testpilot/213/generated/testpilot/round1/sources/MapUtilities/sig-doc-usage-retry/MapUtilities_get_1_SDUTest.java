package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#get(Map, Object, Object)}.
 */
public class MapUtilities_get_1_SDUTest {

    @Test
    public void testGet() {
        // Prepare a raw map so we can inject values of different types.
        Map<Object, Object> rawMap = new HashMap<>();

        // 1. Normal retrieval – key exists and value is non‑null.
        rawMap.put("present", "found");
        String result = MapUtilities.<String>get(rawMap, "present", "default");
        assertEquals("found", result);

        // 2. Missing key – should return the supplied default.
        String missing = MapUtilities.<String>get(rawMap, "absent", "default");
        assertEquals("default", missing);

        // 3. Null value – should also return the default.
        rawMap.put("nullValue", null);
        String nullResult = MapUtilities.<String>get(rawMap, "nullValue", "default");
        assertEquals("default", nullResult);

        // 4. Type mismatch – the map contains an Integer but we ask for a String.
        rawMap.put("wrongType", Integer.valueOf(42));
        try {
            MapUtilities.<String>get(rawMap, "wrongType", "default");
            fail("Expected a ClassCastException due to type mismatch");
        } catch (ClassCastException e) {
            // Expected path – verify the message mentions the offending key/value.
            assertTrue(e.getMessage().contains("java.lang.Integer"));
        }
    }
}
