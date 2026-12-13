package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class MapUtilities_isEmpty_3_SBTest {

    @Test
    public void testIsEmpty() {
        // null map should be considered empty
        Map<?, ?> nullMap = null;
        assertTrue("null map must be reported as empty", MapUtilities.isEmpty(nullMap));

        // an explicitly empty map should be considered empty
        Map<String, String> emptyMap = new HashMap<>();
        assertTrue("empty map must be reported as empty", MapUtilities.isEmpty(emptyMap));

        // a map with at least one entry should not be considered empty
        Map<String, String> nonEmptyMap = new HashMap<>();
        nonEmptyMap.put("key", "value");
        assertFalse("non‑empty map must be reported as not empty", MapUtilities.isEmpty(nonEmptyMap));
    }
}
