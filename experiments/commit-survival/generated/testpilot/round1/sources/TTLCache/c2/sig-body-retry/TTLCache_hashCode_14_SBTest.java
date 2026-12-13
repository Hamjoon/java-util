package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_hashCode_14_SBTest {

    @Test
    public void testHashCode() {
        // Create a cache instance (explicit generic type arguments are required for the default constructor)
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>();

        // Populate the cache with a mixture of normal, null‑key and null‑value entries.
        cache.put("alpha", 10);
        cache.put("beta", 20);
        cache.put(null, 30);
        cache.put("gamma", null);

        // Compute the expected hash code using the same algorithm as TTLCache#hashCode()
        int expected = 1;
        // The iteration order of entrySet is expected to follow the internal linked list order.
        for (java.util.Map.Entry<String, Integer> e : cache.entrySet()) {
            Object key = e.getKey();
            Object value = e.getValue();
            expected = 31 * expected + (key == null ? 0 : key.hashCode());
            expected = 31 * expected + (value == null ? 0 : value.hashCode());
        }

        // Verify that the cache's hashCode matches the manually computed value.
        assertEquals("TTLCache.hashCode() should follow the documented algorithm", expected, cache.hashCode());

        // Mutate the cache and ensure the hash code changes accordingly.
        cache.put("delta", 40);
        int newExpected = 1;
        for (java.util.Map.Entry<String, Integer> e : cache.entrySet()) {
            Object key = e.getKey();
            Object value = e.getValue();
            newExpected = 31 * newExpected + (key == null ? 0 : key.hashCode());
            newExpected = 31 * newExpected + (value == null ? 0 : value.hashCode());
        }
        assertEquals("After modification, hashCode should reflect the new contents", newExpected, cache.hashCode());
        assertNotEquals("Hash code should change after adding a new entry", expected, cache.hashCode());
    }
}
