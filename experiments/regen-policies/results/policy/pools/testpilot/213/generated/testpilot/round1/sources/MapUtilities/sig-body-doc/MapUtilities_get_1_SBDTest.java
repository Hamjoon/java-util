package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class MapUtilities_get_1_SBDTest {

    @Test
    public void testGet() {
        // Simple map with a present value
        Map<String, String> stringMap = new HashMap<>();
        stringMap.put("key1", "value1");
        assertEquals("value1", MapUtilities.get(stringMap, "key1", "default"));

        // Missing key should return the default
        assertEquals("default", MapUtilities.get(stringMap, "missingKey", "default"));

        // Null value stored in the map should also trigger the default
        stringMap.put("nullKey", null);
        assertEquals("default", MapUtilities.get(stringMap, "nullKey", "default"));

        // Verify behavior with a different generic type (Integer)
        Map<Integer, Integer> intMap = new HashMap<>();
        intMap.put(42, 100);
        assertEquals(Integer.valueOf(100), MapUtilities.get(intMap, 42, 0));

        // Missing integer key returns the supplied default
        assertEquals(Integer.valueOf(0), MapUtilities.get(intMap, 99, 0));
    }
}
