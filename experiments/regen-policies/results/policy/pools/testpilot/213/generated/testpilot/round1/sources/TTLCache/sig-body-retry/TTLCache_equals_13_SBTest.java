package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code equals(Object)} implementation of {@link TTLCache}.
 */
public class TTLCache_equals_13_SBTest {

    @Test
    public void testEquals() {
        // ----- Setup two TTLCache instances with identical content -----
        TTLCache<String, Integer> cacheA = new TTLCache<String, Integer>();
        TTLCache<String, Integer> cacheB = new TTLCache<String, Integer>();
        cacheA.put("one", 1);
        cacheA.put("two", 2);
        cacheB.put("one", 1);
        cacheB.put("two", 2);

        // ----- Equality with another TTLCache having the same entries -----
        assertTrue("Two TTLCache instances with identical entries should be equal", cacheA.equals(cacheB));

        // ----- Equality with a plain Map having the same entries -----
        Map<String, Integer> plainMap = new HashMap<>();
        plainMap.put("one", 1);
        plainMap.put("two", 2);
        assertTrue("TTLCache should be equal to any Map with the same entry set", cacheA.equals(plainMap));

        // ----- Inequality when the other Map has different content -----
        Map<String, Integer> differentMap = new HashMap<>();
        differentMap.put("one", 1);          // missing "two"
        differentMap.put("three", 3);        // extra entry
        assertFalse("TTLCache should not be equal to a Map with a different entry set", cacheA.equals(differentMap));

        // ----- Inequality with null -----
        assertFalse("TTLCache should not be equal to null", cacheA.equals(null));

        // ----- Inequality with a non‑Map object -----
        assertFalse("TTLCache should not be equal to an object that is not a Map", cacheA.equals("not a map"));
    }
}
