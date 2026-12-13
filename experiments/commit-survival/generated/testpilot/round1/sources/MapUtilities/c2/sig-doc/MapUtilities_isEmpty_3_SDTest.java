package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class MapUtilities_isEmpty_3_SDTest {

    @Test
    public void testIsEmpty() {
        // null map should be considered empty
        Map<String, String> nullMap = null;
        assertTrue("null map should be empty", MapUtilities.isEmpty(nullMap));

        // empty map should be considered empty
        Map<String, String> emptyMap = new HashMap<>();
        assertTrue("empty map should be empty", MapUtilities.isEmpty(emptyMap));

        // map with one entry should not be considered empty
        Map<String, String> nonEmptyMap = new HashMap<>();
        nonEmptyMap.put("key", "value");
        assertFalse("non‑empty map should not be empty", MapUtilities.isEmpty(nonEmptyMap));
    }
}
