package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;

public class MapUtilities_isEmpty_3_SDUTest {

    @Test
    public void testIsEmpty() {
        // null map should be considered empty
        Map<String, Integer> nullMap = null;
        assertTrue("null map should be empty", MapUtilities.isEmpty(nullMap));

        // an explicitly empty map should be considered empty
        Map<String, Integer> emptyMap = new HashMap<>();
        assertTrue("new empty HashMap should be empty", MapUtilities.isEmpty(emptyMap));

        // an immutable empty map should also be considered empty
        Map<String, Integer> immutableEmpty = Collections.emptyMap();
        assertTrue("Collections.emptyMap() should be empty", MapUtilities.isEmpty(immutableEmpty));

        // a map with a single entry should not be empty
        Map<String, Integer> nonEmptyMap = new HashMap<>();
        nonEmptyMap.put("key", 42);
        assertFalse("map with one entry should not be empty", MapUtilities.isEmpty(nonEmptyMap));

        // a map containing a null key/value is still non‑empty
        Map<String, Integer> mapWithNull = new HashMap<>();
        mapWithNull.put(null, null);
        assertFalse("map containing null key/value should not be empty", MapUtilities.isEmpty(mapWithNull));
    }
}
