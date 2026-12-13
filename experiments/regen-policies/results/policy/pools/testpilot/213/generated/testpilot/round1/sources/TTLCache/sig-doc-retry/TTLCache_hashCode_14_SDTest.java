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
        assertEquals("Empty caches should have the same hashCode",
                cache1.hashCode(), cache2.hashCode());

        // Populate both caches with the same key/value pairs in the SAME order.
        cache1.put("alpha", 1);
        cache1.put("beta", 2);

        cache2.put("alpha", 1);
        cache2.put("beta", 2);

        // When the logical content and insertion order are identical,
        // the hash codes must be equal.
        assertEquals("Caches with identical content and insertion order should have the same hashCode",
                cache1.hashCode(), cache2.hashCode());

        // Populate a new cache with the same content but in a DIFFERENT order.
        TTLCache<String, Integer> cache3 = new TTLCache<>(1000L);
        cache3.put("beta", 2);
        cache3.put("alpha", 1);

        // The current implementation of TTLCache bases hashCode on insertion order,
        // therefore the hash codes are expected to differ.
        assertNotEquals("Caches with identical content but different insertion order should have different hashCodes",
                cache1.hashCode(), cache3.hashCode());

        // Change the content of one cache and verify that the hash code changes.
        cache3.put("gamma", 3);
        assertNotEquals("Caches with different content should have different hashCodes",
                cache1.hashCode(), cache3.hashCode());
    }
}
