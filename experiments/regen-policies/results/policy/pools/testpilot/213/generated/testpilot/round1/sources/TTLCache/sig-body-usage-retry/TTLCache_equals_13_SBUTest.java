package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code equals(Object)} implementation of {@link TTLCache}.
 */
public class TTLCache_equals_13_SBUTest {

    @Test
    public void testEquals() {
        // Create a TTLCache and populate it with some entries
        TTLCache<String, Integer> cache1 = new TTLCache<String, Integer>();
        cache1.put("one", 1);
        cache1.put("two", 2);

        // Equality with itself (reflexive)
        assertTrue("Cache should be equal to itself", cache1.equals(cache1));

        // Equality with another TTLCache having the same entries
        TTLCache<String, Integer> cache2 = new TTLCache<String, Integer>();
        cache2.put("one", 1);
        cache2.put("two", 2);
        assertTrue("Cache should be equal to another cache with identical entries", cache1.equals(cache2));

        // Equality with a plain Map (HashMap) having the same entries
        Map<String, Integer> mapSame = new HashMap<>();
        mapSame.put("one", 1);
        mapSame.put("two", 2);
        assertTrue("Cache should be equal to a Map with identical entries", cache1.equals(mapSame));

        // Inequality with a Map that has different content
        Map<String, Integer> mapDiff = new HashMap<>();
        mapDiff.put("one", 1);
        mapDiff.put("three", 3);
        assertFalse("Cache should not be equal to a Map with different entries", cache1.equals(mapDiff));

        // Inequality with null
        assertFalse("Cache should not be equal to null", cache1.equals(null));

        // Inequality with an object that is not a Map
        assertFalse("Cache should not be equal to a non‑Map object", cache1.equals("not a map"));
    }
}
