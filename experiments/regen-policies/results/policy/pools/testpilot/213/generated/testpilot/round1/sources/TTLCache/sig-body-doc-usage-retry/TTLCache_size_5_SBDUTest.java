package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class TTLCache_size_5_SBDUTest {

    @Test
    public void testSize() throws Exception {
        // Create a cache with a relatively long TTL (1 second) so entries stay alive during the test
        TTLCache<String, String> cache = new TTLCache<>(1000L);
        assertEquals("New cache should be empty", 0, cache.size());

        // Add two entries and verify size increments
        cache.put("one", "1");
        cache.put("two", "2");
        assertEquals("Cache should contain two entries after two puts", 2, cache.size());

        // Remove one entry and verify size decrements
        cache.remove("one");
        assertEquals("Cache should contain one entry after a removal", 1, cache.size());

        // Clear the cache and verify size is zero
        cache.clear();
        assertEquals("Cache should be empty after clear()", 0, cache.size());

        // Verify that entries expire automatically
        TTLCache<String, String> expiringCache = new TTLCache<>(50L); // 50 ms TTL
        expiringCache.put("temp", "value");
        assertEquals("Cache should contain the entry immediately after put", 1, expiringCache.size());

        // Wait longer than the TTL and then purge expired entries
        Thread.sleep(120L);
        expiringCache.purge(); // <-- ensure expired entries are removed

        assertEquals("Cache should be empty after the entry's TTL has elapsed", 0, expiringCache.size());
    }
}
