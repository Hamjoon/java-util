package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_hashCode_14_SBTest {

    @Test
    public void testHashCode() {
        // Create a cache instance (default constructor is available in the library)
        TTLCache<String, Integer> cache = new TTLCache<>();

        // Populate the cache with a mixture of normal and null keys/values
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put(null, 3);
        cache.put("c", null);

        // Compute the expected hash code using the same algorithm as TTLCache.hashCode()
        int expected = 1;
        expected = 31 * expected + ("a".hashCode());
        expected = 31 * expected + Integer.valueOf(1).hashCode();
        expected = 31 * expected + ("b".hashCode());
        expected = 31 * expected + Integer.valueOf(2).hashCode();
        expected = 31 * expected + 0;                     // null key contributes 0
        expected = 31 * expected + Integer.valueOf(3).hashCode();
        expected = 31 * expected + ("c".hashCode());
        expected = 31 * expected + 0;                     // null value contributes 0

        // Verify that the cache's hashCode matches the manually calculated value
        assertEquals("Hash code should match expected calculation", expected, cache.hashCode());

        // Mutate the cache and ensure the hash code changes accordingly
        cache.put("d", 4);
        assertNotEquals("Hash code should change after modification", expected, cache.hashCode());
    }
}
