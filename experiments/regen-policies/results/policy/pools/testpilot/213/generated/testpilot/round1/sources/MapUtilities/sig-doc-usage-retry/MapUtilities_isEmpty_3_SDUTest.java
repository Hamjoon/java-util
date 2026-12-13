package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapUtilities_isEmpty_3_SDUTest {

    @Test
    public void testIsEmpty() {
        // null map should be considered empty
        Map<String, Integer> nullMap = null;
        assertTrue("null map must be reported as empty", MapUtilities.isEmpty(nullMap));

        // empty HashMap should be considered empty
        Map<String, Integer> emptyHashMap = new HashMap<>();
        assertTrue("empty HashMap must be reported as empty", MapUtilities.isEmpty(emptyHashMap));

        // HashMap with a single entry should not be empty
        Map<String, Integer> nonEmptyHashMap = new HashMap<>();
        nonEmptyHashMap.put("one", 1);
        assertFalse("HashMap with entries must be reported as non‑empty", MapUtilities.isEmpty(nonEmptyHashMap));

        // HashMap with a null key and a null value is still non‑empty
        Map<String, Integer> hashMapWithNulls = new HashMap<>();
        hashMapWithNulls.put(null, null);
        assertFalse("HashMap containing a null key/value must be reported as non‑empty", MapUtilities.isEmpty(hashMapWithNulls));

        // Ensure the method does not modify the map
        int sizeBefore = nonEmptyHashMap.size();
        MapUtilities.isEmpty(nonEmptyHashMap);
        assertEquals("Map size must remain unchanged after isEmpty call", sizeBefore, nonEmptyHashMap.size());
    }
}
