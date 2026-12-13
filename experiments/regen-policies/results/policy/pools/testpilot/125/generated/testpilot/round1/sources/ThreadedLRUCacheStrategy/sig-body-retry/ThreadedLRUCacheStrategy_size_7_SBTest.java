package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_size_7_SBTest {

    @Test
    public void testSize() {
        // The ThreadedLRUCacheStrategy constructor requires two int arguments:
        // maxEntries and concurrencyLevel (or a similar second parameter). Use
        // reasonable defaults for the test.
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(10, 2);

        // Initially the cache should be empty.
        assertEquals("Empty cache should have size 0", 0, cache.size());

        // Add a few entries.
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        cache.put("key3", "value3");

        // Verify that size reflects the number of inserted entries.
        assertEquals("Cache should contain 3 entries", 3, cache.size());

        // Remove one entry and verify the size decreases.
        cache.remove("key2");
        assertEquals("Cache should contain 2 entries after removal", 2, cache.size());

        // Clear the cache and verify size returns to zero.
        cache.clear();
        assertEquals("Cache should be empty after clear()", 0, cache.size());
    }
}
