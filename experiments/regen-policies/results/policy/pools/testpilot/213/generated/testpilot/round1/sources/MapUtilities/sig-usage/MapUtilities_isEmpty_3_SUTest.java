package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class MapUtilities_isEmpty_3_SUTest {

    @Test
    public void testIsEmpty() {
        // null map should be considered empty
        assertTrue("null map should be empty", MapUtilities.isEmpty(null));

        // an explicitly created empty map should be considered empty
        Map<String, Integer> emptyMap = new HashMap<>();
        assertTrue("empty map should be empty", MapUtilities.isEmpty(emptyMap));

        // a map containing at least one entry should not be considered empty
        Map<String, Integer> nonEmptyMap = new HashMap<>();
        nonEmptyMap.put("key", 42);
        assertFalse("non‑empty map should not be empty", MapUtilities.isEmpty(nonEmptyMap));
    }
}
