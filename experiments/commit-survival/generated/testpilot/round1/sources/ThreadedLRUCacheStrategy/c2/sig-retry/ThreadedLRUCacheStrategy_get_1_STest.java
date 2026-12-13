package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_get_1_STest {

    @Test
    public void testGet() {
        // Create a cache with a small max size so we can test eviction.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<String, Integer>(2);

        // Populate the cache.
        cache.put("first", 1);
        cache.put("second", 2);

        // Verify that existing keys are returned correctly.
        assertEquals(Integer.valueOf(1), cache.get("first"));
        assertEquals(Integer.valueOf(2), cache.get("second"));

        // Verify that a missing key returns null.
        assertNull(cache.get("missing"));

        // Access "first" to make it most‑recently used.
        cache.get("first");

        // Add a third entry, which should cause the least‑recently used entry ("second") to be evicted.
        cache.put("third", 3);

        // "second" should have been evicted.
        assertNull(cache.get("second"));

        // "first" should still be present because it was accessed recently.
        assertEquals(Integer.valueOf(1), cache.get("first"));

        // "third" should be present as it was just added.
        assertEquals(Integer.valueOf(3), cache.get("third"));
    }
}
