package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.TimeUnit;

/**
 * Tests for {@link TTLCache#isEmpty()}.
 */
public class TTLCache_isEmpty_6_STest {

    @Test
    public void testIsEmpty() throws Exception {
        // Create a cache with a short TTL (100 ms) so we can test expiration without long waits.
        TTLCache<String, String> cache = new TTLCache<String, String>(100L, TimeUnit.MILLISECONDS);

        // 1. Freshly created cache must be empty.
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // 2. After inserting an entry the cache must report non‑empty.
        cache.put("key1", "value1");
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // 3. After the entry expires the cache should become empty again.
        // Wait a little longer than the TTL to guarantee expiration.
        Thread.sleep(150L);
        // Access the cache to trigger any lazy cleanup that TTLCache may perform.
        cache.get("key1");
        assertTrue("Cache should be empty after the entry has expired", cache.isEmpty());
    }
}
