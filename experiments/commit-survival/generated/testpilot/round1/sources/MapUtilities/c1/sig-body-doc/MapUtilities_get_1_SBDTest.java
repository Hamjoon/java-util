package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class MapUtilities_get_1_SBDTest {

    @Test
    public void testGet() {
        // Map with String values
        Map<String, String> stringMap = new HashMap<>();
        stringMap.put("a", "alpha");
        stringMap.put("b", null); // explicit null value

        // 1. Existing non‑null entry returns the stored value
        assertEquals("alpha", MapUtilities.get(stringMap, "a", "default"));

        // 2. Existing entry with null value returns the default
        assertEquals("default", MapUtilities.get(stringMap, "b", "default"));

        // 3. Missing key returns the default
        assertEquals("default", MapUtilities.get(stringMap, "c", "default"));

        // 4. Verify that the returned instance is the same when present
        String sameInstance = "sameInstance";
        stringMap.put("d", sameInstance);
        assertSame(sameInstance, MapUtilities.get(stringMap, "d", "other"));

        // Map with Integer values
        Map<Integer, Integer> intMap = new HashMap<>();
        intMap.put(1, 100);

        // 5. Existing integer entry returns the stored value
        assertEquals(Integer.valueOf(100), MapUtilities.get(intMap, 1, 0));

        // 6. Missing integer key returns the default
        assertEquals(Integer.valueOf(0), MapUtilities.get(intMap, 2, 0));
    }
}
