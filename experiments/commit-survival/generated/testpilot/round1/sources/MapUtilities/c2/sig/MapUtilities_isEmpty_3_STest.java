package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class MapUtilities_isEmpty_3_STest {

    @Test
    public void testIsEmpty() {
        // null map should be considered empty
        assertTrue("null map should be empty", MapUtilities.isEmpty(null));

        // an explicitly created empty map should be empty
        Map<String, String> emptyMap = new HashMap<>();
        assertTrue("empty map should be empty", MapUtilities.isEmpty(emptyMap));

        // a map with at least one entry should not be empty
        Map<String, String> nonEmptyMap = new HashMap<>();
        nonEmptyMap.put("key", "value");
        assertFalse("non‑empty map should not be empty", MapUtilities.isEmpty(nonEmptyMap));

        // ensure the method does not modify the map
        assertEquals("map size should remain unchanged", 1, nonEmptyMap.size());
    }
}
