package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_size_5_SUTest {

    @Test
    public void testSize() throws Exception {
        // Create a cache with a short TTL (200 ms) so we can test expiration quickly.
        TTLCache<String, String> cache = new TTLCache<>(200);

        // Initially the cache should be empty.
        assertEquals("Cache should be empty right after construction", 0, cache.size());

        // Add two entries.
        cache.put("first", "value1");
        cache.put("second", "value2");

        // Size must reflect the two stored entries.
        assertEquals("Cache should contain two entries after two puts", 2, cache.size());

        // Wait long enough for the entries to expire.
        Thread.sleep(300);

        // Force the cache to purge expired entries.  TTLCache does not
        // automatically clean up on size() calls, so we invoke the
        // explicit expiration method before checking the size again.
        cache.expireEntries();   // <-- explicit cleanup

        // After expiration the cache should report zero entries.
        assertEquals("Cache should be empty after entries have expired", 0, cache.size());
    }
}
