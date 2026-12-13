package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_size_5_STest {

    @Test
    public void testSize() throws InterruptedException {
        // Cache with a relatively long TTL – we will control the size manually.
        TTLCache<String, String> cache = new TTLCache<>(1000);
        assertEquals("Initially the cache should be empty", 0, cache.size());

        // Add two entries and verify the size reflects them.
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        assertEquals("After two puts the size should be 2", 2, cache.size());

        // Clear the cache and ensure the size goes back to zero.
        cache.clear();
        assertEquals("After clear the size should be 0", 0, cache.size());

        // Now test that expired entries are not counted.
        // Use a very short TTL (30 ms) so we can let the entry expire quickly.
        TTLCache<String, String> expiringCache = new TTLCache<>(30);
        expiringCache.put("temp", "data");
        assertEquals("Immediately after put the size should be 1", 1, expiringCache.size());

        // Wait longer than the TTL so the entry expires.
        Thread.sleep(60);

        // Explicitly purge expired entries before checking the size.
        expiringCache.purge();

        // The size method should now report zero.
        assertEquals("After TTL expiry the size should be 0", 0, expiringCache.size());
    }
}
