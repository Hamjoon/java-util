package com.cedarsoftware.util.cache;

import org.junit.Test;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_get_2_STest {

    @Test
    public void testGet() {
        // Create a cache and configure its maximum size.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>();
        cache.setMaxSize(2);   // configure the cache to hold at most 2 entries

        // Populate the cache with two entries.
        cache.put("first", 1);
        cache.put("second", 2);

        // Verify that a present key returns its value.
        assertEquals(Integer.valueOf(1), cache.get("first"));
        // Verify that a missing key returns null.
        assertNull(cache.get("missing"));

        // Access "first" again to make it the most‑recently used entry.
        cache.get("first");

        // Insert a third entry, which should cause the least‑recently used entry ("second") to be evicted.
        cache.put("third", 3);

        // "second" must have been evicted.
        assertNull("Least‑recently used entry should be evicted", cache.get("second"));
        // "first" and "third" must still be present.
        assertEquals(Integer.valueOf(1), cache.get("first"));
        assertEquals(Integer.valueOf(3), cache.get("third"));
    }
}
