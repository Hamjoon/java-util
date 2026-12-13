package com.cedarsoftware.util.cache;

import org.junit.Test;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_clear_6_STest {

    @Test
    public void testClear() {
        // Create a cache with a modest max size
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>();
        // The strategy does not expose a constructor that takes the max size directly,
        // so we configure it after construction.
        cache.setMaxSize(5);

        // Populate the cache
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        // Verify that the entries are present
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(Integer.valueOf(3), cache.get("three"));
        assertTrue(cache.size() > 0);

        // Clear the cache
        cache.clear();

        // After clear the cache should be empty
        assertEquals(0, cache.size());
        assertNull(cache.get("one"));
        assertNull(cache.get("two"));
        assertNull(cache.get("three"));

        // Adding new entries after a clear should work normally
        cache.put("four", 4);
        assertEquals(Integer.valueOf(4), cache.get("four"));
        assertEquals(1, cache.size());

        // Clear an already‑empty cache should not cause any exception and remain empty
        cache.clear();
        assertEquals(0, cache.size());
        assertNull(cache.get("four"));
    }
}
