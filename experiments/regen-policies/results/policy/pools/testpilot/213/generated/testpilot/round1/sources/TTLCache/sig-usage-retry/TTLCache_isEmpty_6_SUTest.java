package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_isEmpty_6_SUTest {

    @Test
    public void testIsEmpty() throws Exception {
        // Create a cache with a very short TTL (10 ms) so we can test expiration quickly.
        TTLCache<String, String> cache = new TTLCache<>(10L);

        // 1. Freshly created cache must be empty.
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // 2. After putting an entry the cache must report non‑empty.
        cache.put("key1", "value1");
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // 3. After clearing the cache it must be empty again.
        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());

        // 4. Verify that an entry expires and the cache becomes empty again.
        cache.put("key2", "value2");
        assertFalse("Cache should not be empty right after put()", cache.isEmpty());

        // Wait longer than the TTL so the entry expires.
        Thread.sleep(30L); // 30 ms > 10 ms TTL

        // Purge expired entries before checking emptiness.
        cache.purge();

        // The cache should now consider itself empty because the only entry has expired.
        assertTrue("Cache should be empty after the entry's TTL has elapsed", cache.isEmpty());
    }
}
