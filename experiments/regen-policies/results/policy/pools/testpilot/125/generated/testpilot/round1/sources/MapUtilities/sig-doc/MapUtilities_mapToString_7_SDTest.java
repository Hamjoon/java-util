package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#mapToString(Map)}.
 */
public class MapUtilities_mapToString_7_SDTest {

    @Test
    public void testMapToString() {
        // Test with a populated LinkedHashMap to guarantee iteration order
        Map<String, Integer> populated = new LinkedHashMap<>();
        populated.put("a", 1);
        populated.put("b", 2);
        populated.put("c", null);
        populated.put(null, 5);

        String expectedPopulated = "{a=1, b=2, c=null, null=5}";
        assertEquals("String representation should match expected format and order",
                     expectedPopulated,
                     MapUtilities.mapToString(populated));

        // Test with an empty map
        Map<String, Integer> empty = new LinkedHashMap<>();
        String expectedEmpty = "{}";
        assertEquals("Empty map should be represented as {}", expectedEmpty,
                     MapUtilities.mapToString(empty));
    }
}
