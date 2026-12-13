package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code equals(Object)} implementation of {@link TTLCache}.
 */
public class TTLCache_equals_13_SBDTest {

    @Test
    public void testEquals() {
        // Create two TTLCache instances with identical contents
        TTLCache<String, Integer> cacheA = new TTLCache<String, Integer>();
        cacheA.put("one", 1);
        cacheA.put("two", 2);

        TTLCache<String, Integer> cacheB = new TTLCache<String, Integer>();
        cacheB.put("one", 1);
        cacheB.put("two", 2);

        // Equality with another TTLCache having the same entries
        assertTrue("Caches with identical entries should be equal", cacheA.equals(cacheB));

        // Equality with a plain Map having the same entries
        Map<String, Integer> plainMap = new HashMap<>();
        plainMap.put("one", 1);
        plainMap.put("two", 2);
        assertTrue("Cache should be equal to a Map with the same entries", cacheA.equals(plainMap));

        // Inequality when the other map has different content
        Map<String, Integer> differentMap = new HashMap<>();
        differentMap.put("one", 1); // missing "two"
        assertFalse("Cache should not be equal to a Map with different entries", cacheA.equals(differentMap));

        // Inequality when compared to null
        assertFalse("Cache should not be equal to null", cacheA.equals(null));

        // Inequality when compared to a non‑Map object
        assertFalse("Cache should not be equal to an object that is not a Map", cacheA.equals("not a map"));
    }
}
