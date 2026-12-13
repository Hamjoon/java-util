package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_clear_6_SUTest {

    @Test
    public void testClear() {
        // Create a cache instance with a reasonable capacity and concurrency level.
        // The constructor of ThreadedLRUCacheStrategy requires two int arguments:
        //   maxSize – the maximum number of entries the cache can hold
        //   concurrencyLevel – the number of segments used for locking
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(10, 4);

        // Populate the cache with a few entries
        cache.put("first", 1);
        cache.put("second", 2);
        cache.put("third", 3);

        // Verify that the entries are present
        assertEquals("Cache should contain three entries before clear()", 3, cache.size());
        assertEquals(Integer.valueOf(1), cache.get("first"));
        assertEquals(Integer.valueOf(2), cache.get("second"));
        assertEquals(Integer.valueOf(3), cache.get("third"));

        // Invoke the method under test
        cache.clear();

        // After clear() the cache must be empty
        assertEquals("Cache should be empty after clear()", 0, cache.size());
        assertNull("Entry 'first' should be removed after clear()", cache.get("first"));
        assertNull("Entry 'second' should be removed after clear()", cache.get("second"));
        assertNull("Entry 'third' should be removed after clear()", cache.get("third"));

        // Ensure the cache can be reused after a clear
        cache.put("newKey", 99);
        assertEquals("Cache should contain one entry after re‑adding post‑clear", 1, cache.size());
        assertEquals(Integer.valueOf(99), cache.get("newKey"));
    }
}
