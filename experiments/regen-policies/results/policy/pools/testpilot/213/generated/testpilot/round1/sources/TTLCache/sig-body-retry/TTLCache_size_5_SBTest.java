package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_size_5_SBTest {

    @Test
    public void testSize() {
        // Create a cache with a reasonable TTL (default constructor is used to avoid
        // dependence on a particular constructor signature).
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>();

        // Initially the cache should be empty.
        assertEquals("Cache should be empty initially", 0, cache.size());

        // Add two distinct entries.
        cache.put("first", 1);
        cache.put("second", 2);
        assertEquals("Cache should contain two entries after two puts", 2, cache.size());

        // Remove one entry and verify the size decreases.
        cache.remove("first");
        assertEquals("Cache should contain one entry after a removal", 1, cache.size());

        // Updating an existing key must not change the size.
        cache.put("second", 99);
        assertEquals("Updating an existing key must not increase size", 1, cache.size());

        // Add a third entry.
        cache.put("third", 3);
        assertEquals("Cache should contain two entries now", 2, cache.size());

        // Clean‑up any expired entries (if the implementation evicts on size()).
        // We cannot reliably force expiration without knowing the TTL, but we can
        // at least assert that size never becomes negative.
        int finalSize = cache.size();
        assertTrue("Size should never be negative", finalSize >= 0);
    }
}
