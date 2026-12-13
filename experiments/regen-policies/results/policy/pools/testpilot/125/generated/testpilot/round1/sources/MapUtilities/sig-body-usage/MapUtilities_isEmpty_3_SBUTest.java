package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class MapUtilities_isEmpty_3_SBUTest {

    @Test
    public void testIsEmpty() {
        // null map should be considered empty
        assertTrue("null map must be reported as empty", MapUtilities.isEmpty(null));

        // an explicitly created empty map should be considered empty
        Map<String, Integer> emptyMap = new HashMap<>();
        assertTrue("empty map must be reported as empty", MapUtilities.isEmpty(emptyMap));

        // a map with at least one entry should not be considered empty
        Map<String, Integer> nonEmptyMap = new HashMap<>();
        nonEmptyMap.put("key", 42);
        assertFalse("non‑empty map must be reported as not empty", MapUtilities.isEmpty(nonEmptyMap));
    }
}
