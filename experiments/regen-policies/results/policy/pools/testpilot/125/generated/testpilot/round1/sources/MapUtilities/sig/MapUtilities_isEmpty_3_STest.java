package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#isEmpty(Map)}.
 */
public class MapUtilities_isEmpty_3_STest {

    @Test
    public void testIsEmpty() {
        // Case 1: null map should be considered empty
        assertTrue("null map should be empty", MapUtilities.isEmpty(null));

        // Case 2: an explicitly empty map should be empty
        Map<String, String> emptyMap = new HashMap<>();
        assertTrue("empty map should be empty", MapUtilities.isEmpty(emptyMap));

        // Case 3: a map with a single entry should not be empty
        Map<String, String> nonEmptyMap = new HashMap<>();
        nonEmptyMap.put("key", "value");
        assertFalse("non‑empty map should not be empty", MapUtilities.isEmpty(nonEmptyMap));

        // Case 4: a map containing a null key/value is still non‑empty
        Map<String, String> mapWithNull = new HashMap<>();
        mapWithNull.put(null, null);
        assertFalse("map with null key/value should not be empty", MapUtilities.isEmpty(mapWithNull));
    }
}
