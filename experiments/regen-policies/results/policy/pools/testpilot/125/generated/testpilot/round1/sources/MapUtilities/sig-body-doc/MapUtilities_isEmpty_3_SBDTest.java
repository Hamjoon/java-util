package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class MapUtilities_isEmpty_3_SBDTest {

    @Test
    public void testIsEmpty() {
        // Case 1: null map should be considered empty
        Map<?, ?> nullMap = null;
        assertTrue("null map should be reported as empty", MapUtilities.isEmpty(nullMap));

        // Case 2: an explicitly empty map should be considered empty
        Map<String, String> emptyMap = new HashMap<>();
        assertTrue("empty map should be reported as empty", MapUtilities.isEmpty(emptyMap));

        // Case 3: a map containing at least one entry should NOT be considered empty
        Map<String, Integer> nonEmptyMap = new HashMap<>();
        nonEmptyMap.put("key", 42);
        assertFalse("non‑empty map should be reported as not empty", MapUtilities.isEmpty(nonEmptyMap));
    }
}
