package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_hashCode_14_SUTest {

    @Test
    public void testHashCode() {
        // Create two caches with different TTL values but the same content
        TTLCache<String, Integer> cache1 = new TTLCache<>(1000L);
        TTLCache<String, Integer> cache2 = new TTLCache<>(2000L);

        // Populate both caches with identical entries
        cache1.put("one", 1);
        cache1.put("two", 2);
        cache2.put("one", 1);
        cache2.put("two", 2);

        // The hash codes should be equal because the underlying maps are equal
        assertEquals("Caches with identical entries must have identical hash codes",
                     cache1.hashCode(), cache2.hashCode());

        // Capture the original hash code
        int originalHash = cache1.hashCode();

        // Modify one cache – the hash code must change
        cache1.put("three", 3);
        assertNotEquals("Hash code must change after the cache content changes",
                        originalHash, cache1.hashCode());
    }
}
