package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class TTLCache_hashCode_14_SBTest {

    @Test
    public void testHashCode() {
        // TTLCache does not have a no‑arg constructor; use the (ttl, maxSize) ctor.
        // The actual values are not important for the hashCode test – they just need to be valid.
        TTLCache<String, Integer> cache = new TTLCache<>(1000, 10);

        // Populate the cache with a mixture of normal and null keys/values
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put(null, 3);
        cache.put("c", null);

        // Compute the expected hash code using the same algorithm that AbstractMap (the superclass of TTLCache)
        // uses – the sum of the hash codes of the map entries.
        int expected = 0;
        for (Map.Entry<String, Integer> e : cache.entrySet()) {
            expected += e.hashCode();
        }

        // Verify that the cache's hashCode matches the expected value
        assertEquals("TTLCache hashCode should match the sum of its entry hash codes",
                     expected, cache.hashCode());
    }
}
