package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_get_2_SUTest {

    @Test
    public void testGet() {
        // The ThreadedLRUCacheStrategy does not provide a constructor that takes the
        // capacity directly, so we create it with the no‑arg constructor and then
        // configure the maximum size via the public setter.
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>();
        cache.setMaxSize(2);               // configure capacity = 2 entries

        // Populate the cache
        cache.put("a", "A");
        cache.put("b", "B");

        // Verify that a present key returns its value
        assertEquals("A", cache.get("a"));

        // Accessing "a" makes it the most‑recently used entry.
        // Adding a third entry forces eviction of the least‑recently used entry ("b").
        cache.put("c", "C");

        // "b" should have been evicted
        assertNull(cache.get("b"));

        // "a" should still be present because it was accessed just before the eviction
        assertEquals("A", cache.get("a"));

        // The newly added entry should be present
        assertEquals("C", cache.get("c"));

        // A key that was never added returns null
        assertNull(cache.get("nonexistent"));
    }
}
