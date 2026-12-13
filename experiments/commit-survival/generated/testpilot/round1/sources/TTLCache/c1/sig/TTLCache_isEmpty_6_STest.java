package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_isEmpty_6_STest {

    @Test
    public void testIsEmpty() throws InterruptedException {
        // Create a TTLCache with a generous TTL (1 second) and a max size of 10 entries.
        TTLCache<String, String> cache = new TTLCache<>(1000L, 10);

        // 1. The cache should be empty immediately after construction.
        assertTrue("Cache should be empty right after construction", cache.isEmpty());

        // 2. After adding an entry, isEmpty() must return false.
        cache.put("key1", "value1");
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // 3. Verify that the entry expires and the cache becomes empty again.
        //    Use a very short TTL to force expiration.
        TTLCache<String, String> shortTTLCache = new TTLCache<>(50L, 10);
        shortTTLCache.put("tempKey", "tempValue");
        // Ensure the entry has time to expire.
        Thread.sleep(100L);
        // Accessing the cache (e.g., size()) forces cleanup of expired entries.
        shortTTLCache.size(); // trigger internal expiration handling
        assertTrue("Cache should be empty after the sole entry expires", shortTTLCache.isEmpty());
    }
}
