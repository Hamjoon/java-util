package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link MapUtilities#get(Map, Object, Object)}.
 */
public class MapUtilities_get_1_SBDTest {

    @Test
    public void testGet() {
        // Integer values map
        Map<String, Integer> intMap = new HashMap<>();
        intMap.put("one", 1);
        intMap.put("nullValue", null);

        // Existing key returns its value
        assertEquals(Integer.valueOf(1), MapUtilities.get(intMap, "one", 99));

        // Missing key returns the default
        assertEquals(Integer.valueOf(99), MapUtilities.get(intMap, "missing", 99));

        // Key present but value null returns the default
        assertEquals(Integer.valueOf(99), MapUtilities.get(intMap, "nullValue", 99));

        // String values map
        Map<Integer, String> strMap = new HashMap<>();
        strMap.put(10, "ten");
        strMap.put(20, null);

        // Existing key returns its value
        assertEquals("ten", MapUtilities.get(strMap, 10, "default"));

        // Missing key returns the default
        assertEquals("default", MapUtilities.get(strMap, 30, "default"));

        // Key present but value null returns the default
        assertEquals("default", MapUtilities.get(strMap, 20, "default"));

        // Verify that the default object instance is returned unchanged
        Object customDef = new Object();
        Map<String, Object> objMap = new HashMap<>();
        assertSame(customDef, MapUtilities.get(objMap, "anyKey", customDef));
    }
}
