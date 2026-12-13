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
        Map<String, String> nullMap = null;
        assertTrue("null map should be reported as empty", MapUtilities.isEmpty(nullMap));

        // empty map should be reported as empty
        Map<String, String> emptyMap = new HashMap<>();
        assertTrue("empty map should be reported as empty", MapUtilities.isEmpty(emptyMap));

        // map with a single entry should not be empty
        Map<String, String> nonEmptyMap = new HashMap<>();
        nonEmptyMap.put("key", "value");
        assertFalse("map with entries should not be reported as empty", MapUtilities.isEmpty(nonEmptyMap));

        // after clearing the map it should be empty again
        nonEmptyMap.clear();
        assertTrue("cleared map should be reported as empty", MapUtilities.isEmpty(nonEmptyMap));
    }
}
