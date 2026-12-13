package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_remove_6_SUTest {

    @Test
    public void testRemove() {
        // The ThreadedLRUCacheStrategy does not have a no‑arg constructor.
        // Provide a reasonable maximum size for the cache (e.g., 10 entries).
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(10);

        // Populate the cache with two entries
        cache.put("first", 10);
        cache.put("second", 20);

        // Verify that the entries are present
        assertEquals(Integer.valueOf(10), cache.get("first"));
        assertEquals(Integer.valueOf(20), cache.get("second"));

        // Remove the first entry and verify the returned value
        Integer removed = cache.remove("first");
        assertEquals(Integer.valueOf(10), removed);

        // After removal, the key should no longer be present
        assertNull(cache.get("first"));

        // The second entry should still be intact
        assertEquals(Integer.valueOf(20), cache.get("second"));

        // Removing a non‑existent key should return null and not affect the cache
        assertNull(cache.remove("nonexistent"));
        assertEquals(Integer.valueOf(20), cache.get("second"));
    }
}
