package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class MapUtilities_get_1_SDTest {

    @SuppressWarnings("unchecked")
    @Test
    public void testGet() {
        // Prepare a raw map that will be cast to a generic Map<?, String>
        Map<Object, Object> rawMap = new HashMap<>();
        rawMap.put("present", "found");
        rawMap.put("nullValue", null);
        rawMap.put("wrongType", 42); // Integer, not a String

        // 1. Existing key returns the associated value
        String found = MapUtilities.get((Map<?, String>) rawMap, "present", "default");
        assertEquals("found", found);

        // 2. Missing key returns the supplied default
        String missing = MapUtilities.get((Map<?, String>) rawMap, "absent", "default");
        assertEquals("default", missing);

        // 3. Null value in the map also results in the default being returned
        String nullResult = MapUtilities.get((Map<?, String>) rawMap, "nullValue", "default");
        assertEquals("default", nullResult);

        // 4. A value of an unexpected type should cause a ClassCastException
        try {
            MapUtilities.get((Map<?, String>) rawMap, "wrongType", "default");
            fail("Expected ClassCastException due to type mismatch");
        } catch (ClassCastException expected) {
            // Expected path – the method should propagate the cast exception
        }
    }
}
