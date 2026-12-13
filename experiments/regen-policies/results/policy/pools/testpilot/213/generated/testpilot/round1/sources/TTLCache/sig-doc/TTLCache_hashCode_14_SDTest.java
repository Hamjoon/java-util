package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_hashCode_14_SDTest {

    @Test
    public void testHashCode() {
        // Create two caches with the same TTL (time‑to‑live) value.
        TTLCache<String, Integer> cache1 = new TTLCache<>(1000L);
        TTLCache<String, Integer> cache2 = new TTLCache<>(1000L);

        // Empty caches must have identical hash codes.
        assertEquals("Empty caches should have the same hashCode", cache1.hashCode(), cache2.hashCode());

        // Populate both caches with the same key/value pairs, but in different insertion order.
        cache1.put("alpha", 1);
        cache1.put("beta", 2);

        cache2.put("beta", 2);
        cache2.put("alpha", 1);

        // The hash code must be based on the logical content, not on insertion order.
        assertEquals("Caches with identical content should have the same hashCode", cache1.hashCode(), cache2.hashCode());

        // Change the content of one cache and verify that the hash code changes.
        cache2.put("gamma", 3);
        assertNotEquals("Caches with different content should have different hashCodes", cache1.hashCode(), cache2.hashCode());
    }
}
