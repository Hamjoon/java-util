package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_get_1_STest {

    @Test
    public void testGet() {
        // Create a cache strategy with a maximum size of 2 entries.
        // The ThreadedLRUCacheStrategy constructor requires both a max size and a concurrency level.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(2, 1);

        // Populate the cache with two entries.
        cache.put("one", 1);
        cache.put("two", 2);

        // Verify that get returns the correct value for an existing key.
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));

        // Access "one" again to make it the most‑recently used entry.
        cache.get("one");

        // Add a third entry, which should cause the least‑recently used entry ("two") to be evicted.
        cache.put("three", 3);

        // "two" should have been evicted.
        assertNull("Expected 'two' to be evicted from the cache", cache.get("two"));

        // The other entries should still be present.
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(3), cache.get("three"));
    }
}
