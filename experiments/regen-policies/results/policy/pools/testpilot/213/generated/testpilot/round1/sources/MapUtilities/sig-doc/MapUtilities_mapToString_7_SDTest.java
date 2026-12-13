package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#mapToString(java.util.Map)}.
 */
public class MapUtilities_mapToString_7_SDTest {

    @Test
    public void testMapToString() {
        // Test with a non‑empty LinkedHashMap to guarantee iteration order
        Map<String, Integer> orderedMap = new LinkedHashMap<>();
        orderedMap.put("alpha", 10);
        orderedMap.put("beta", 20);
        orderedMap.put("gamma", 30);
        String expectedOrdered = "{alpha=10, beta=20, gamma=30}";
        assertEquals("Ordered map should be rendered preserving insertion order",
                     expectedOrdered,
                     MapUtilities.mapToString(orderedMap));

        // Test with an empty map
        Map<String, String> emptyMap = new HashMap<>();
        String expectedEmpty = "{}";
        assertEquals("Empty map should be rendered as {}",
                     expectedEmpty,
                     MapUtilities.mapToString(emptyMap));
    }
}
