package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsKey_8_SUTest {

    @Test
    public void testContainsKey() {
        // Create a cache with a capacity of 2 entries.
        // ThreadedLRUCacheStrategy expects both a capacity and a concurrency level.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(2, 2);

        // Populate the cache.
        cache.put("first", 1);
        cache.put("second", 2);

        // Verify that the keys we added are reported as present.
        assertTrue("Cache should contain key 'first'", cache.containsKey("first"));
        assertTrue("Cache should contain key 'second'", cache.containsKey("second"));

        // Verify that a non‑existent key is reported as absent.
        assertFalse("Cache should not contain key 'third'", cache.containsKey("third"));

        // Access 'first' to make it the most‑recently used entry.
        assertEquals(Integer.valueOf(1), cache.get("first"));

        // Add a third entry, which should cause the least‑recently used entry ('second') to be evicted.
        cache.put("third", 3);

        // After eviction, 'first' and 'third' must still be present, while 'second' must be gone.
        assertTrue("Cache should still contain key 'first' after eviction", cache.containsKey("first"));
        assertTrue("Cache should contain newly added key 'third'", cache.containsKey("third"));
        assertFalse("Cache should have evicted key 'second' as LRU", cache.containsKey("second"));
    }
}
