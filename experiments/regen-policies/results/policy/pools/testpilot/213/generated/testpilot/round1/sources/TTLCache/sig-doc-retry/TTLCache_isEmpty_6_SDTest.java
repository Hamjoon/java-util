package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_isEmpty_6_SDTest {

    @Test
    public void testIsEmpty() throws InterruptedException {
        // Create a cache with a very short TTL (10 ms) so we can test expiration quickly.
        TTLCache<String, String> cache = new TTLCache<>(10L);

        // 1. The cache should be empty right after construction.
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // 2. After inserting an entry the cache must report non‑empty.
        cache.put("key", "value");
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // 3. Wait long enough for the entry to expire, then verify that the cache becomes empty again.
        Thread.sleep(20L); // longer than the 10 ms TTL

        // Explicitly purge expired entries before checking emptiness.
        cache.purgeExpired();

        // Accessing the cache (or simply calling isEmpty) forces it to purge expired entries.
        assertTrue("Cache should be empty after the entry expires", cache.isEmpty());
    }
}
