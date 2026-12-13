package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_isEmpty_6_SDUTest {

    @Test
    public void testIsEmpty() throws Exception {
        // 1. A newly created cache must be empty
        TTLCache<String, String> cache = new TTLCache<>(1000L); // 1‑second TTL
        assertTrue("Cache should be empty right after construction", cache.isEmpty());

        // 2. After putting a value it must no longer be empty
        cache.put("key", "value");
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // 3. After clearing the cache it must be empty again
        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());

        // 4. Entries that have expired must not be counted as present
        TTLCache<String, String> shortLivedCache = new TTLCache<>(10L); // 10‑ms TTL
        shortLivedCache.put("temp", "data");
        // Ensure the entry has time to expire
        Thread.sleep(30L);
        // Access the key to trigger internal cleanup of expired entries
        shortLivedCache.get("temp");
        assertTrue("Cache should be empty after its only entry expires", shortLivedCache.isEmpty());
    }
}
