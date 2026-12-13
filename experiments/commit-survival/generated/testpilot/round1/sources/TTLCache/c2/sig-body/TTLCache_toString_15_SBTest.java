package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class TTLCache_toString_15_SBTest {

    @Test
    public void testToString() {
        // Empty cache should produce "{}"
        TTLCache<String, Integer> emptyCache = new TTLCache<>();
        assertEquals("{}", emptyCache.toString());

        // Populate cache with a few entries
        TTLCache<String, Integer> cache = new TTLCache<>();
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        String result = cache.toString();

        // Basic format checks
        assertTrue("Result should start with '{'", result.startsWith("{"));
        assertTrue("Result should end with '}'", result.endsWith("}"));

        // Strip surrounding braces and split into key=value parts
        String inner = result.substring(1, result.length() - 1);
        Set<String> actualParts = new HashSet<>();
        if (!inner.isEmpty()) {
            actualParts.addAll(Arrays.asList(inner.split(", ")));
        }

        // Expected key=value strings (order‑independent)
        Set<String> expectedParts = new HashSet<>(Arrays.asList(
                "a=1",
                "b=2",
                "c=3"
        ));

        assertEquals("toString() should contain all entries in any order", expectedParts, actualParts);
    }
}
