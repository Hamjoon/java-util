package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_size_5_SBUTest {

    @Test
    public void testSize() throws InterruptedException {
        // Create a cache with a short TTL (200 ms) so we can also test expiration.
        TTLCache<String, Integer> cache = new TTLCache<>(200);

        // Initially the cache should be empty.
        assertEquals("Cache should be empty after construction", 0, cache.size());

        // Add two entries and verify the size reflects them.
        cache.put("one", 1);
        cache.put("two", 2);
        assertEquals("Cache size after two puts", 2, cache.size());

        // Remove one entry and verify the size decreases.
        cache.remove("one");
        assertEquals("Cache size after removing one entry", 1, cache.size());

        // Wait for the remaining entry to expire.
        Thread.sleep(300);

        // After expiration the cache should report size 0.
        assertEquals("Cache size after entries have expired", 0, cache.size());
    }
}
