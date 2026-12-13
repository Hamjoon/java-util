package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class MapUtilities_get_1_STest {

    @Test
    public void testGet() {
        // Simple map with String keys and Integer values
        Map<String, Integer> stringIntMap = new HashMap<>();
        stringIntMap.put("one", 1);
        stringIntMap.put("nullValue", null);

        // Existing key returns its value
        assertEquals(Integer.valueOf(1), MapUtilities.get(stringIntMap, "one", 99));

        // Missing key returns the supplied default
        assertEquals(Integer.valueOf(99), MapUtilities.get(stringIntMap, "missing", 99));

        // Key present but value is null returns the default (MapUtilities treats null as missing)
        assertEquals(Integer.valueOf(99), MapUtilities.get(stringIntMap, "nullValue", 99));

        // Map with Integer keys and String values
        Map<Integer, String> intStringMap = new HashMap<>();
        intStringMap.put(10, "ten");

        // Existing key returns its value
        assertEquals("ten", MapUtilities.get(intStringMap, 10, "default"));

        // Key of wrong type (String instead of Integer) is not found, default is returned
        assertEquals("default", MapUtilities.get(intStringMap, "10", "default"));
    }
}
