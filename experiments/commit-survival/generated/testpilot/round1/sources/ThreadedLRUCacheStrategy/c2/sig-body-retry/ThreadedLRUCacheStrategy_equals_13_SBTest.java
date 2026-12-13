package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#equals(Object)}.
 */
public class ThreadedLRUCacheStrategy_equals_13_SBTest {

    @Test
    public void testEquals() {
        // ThreadedLRUCacheStrategy does not have a no‑arg constructor; it requires an
        // initial capacity (or max size).  Use a modest size for the test.
        ThreadedLRUCacheStrategy<String, Integer> cache1 = new ThreadedLRUCacheStrategy<>(10);
        ThreadedLRUCacheStrategy<String, Integer> cache2 = new ThreadedLRUCacheStrategy<>(10);

        cache1.put("alpha", 1);
        cache1.put("beta", 2);

        cache2.put("alpha", 1);
        cache2.put("beta", 2);

        // 1. Equality with another ThreadedLRUCacheStrategy having the same entries
        assertTrue("Caches with identical entries should be equal", cache1.equals(cache2));

        // 2. Equality with a plain Map that has the same entries
        Map<String, Integer> plainMap = new HashMap<>();
        plainMap.put("alpha", 1);
        plainMap.put("beta", 2);
        assertTrue("Cache should be equal to any Map with the same entry set", cache1.equals(plainMap));

        // 3. Inequality when the other map has a different entry
        cache2.put("gamma", 3);
        assertFalse("Caches with differing entries should not be equal", cache1.equals(cache2));

        // 4. Inequality when the argument is not a Map
        assertFalse("Cache should not be equal to a non‑Map object", cache1.equals("not a map"));

        // 5. Reflexivity: an object must be equal to itself
        assertTrue("Cache must be equal to itself", cache1.equals(cache1));
    }
}
