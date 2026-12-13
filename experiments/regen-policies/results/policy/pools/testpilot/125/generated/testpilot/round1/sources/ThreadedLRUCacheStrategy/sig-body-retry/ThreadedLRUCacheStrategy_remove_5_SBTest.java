package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_remove_5_SBTest {

    @Test
    public void testRemove() {
        // Create a cache with a reasonable max size
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<String, Integer>(5);

        // Populate the cache
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        // Verify that the values are present
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(Integer.valueOf(3), cache.get("three"));
        assertEquals(3, cache.size());

        // Remove an existing key and verify the returned value
        Integer removed = cache.remove("two");
        assertEquals(Integer.valueOf(2), removed);

        // The removed key should no longer be in the cache
        assertNull(cache.get("two"));
        // Size should have decreased by one
        assertEquals(2, cache.size());

        // Removing a non‑existent key should return null and not affect the cache
        assertNull(cache.remove("nonexistent"));
        assertEquals(2, cache.size());

        // Remove the remaining keys to ensure subsequent removals also work
        assertEquals(Integer.valueOf(1), cache.remove("one"));
        assertEquals(Integer.valueOf(3), cache.remove("three"));
        assertEquals(0, cache.size());
        assertNull(cache.get("one"));
        assertNull(cache.get("three"));
    }
}
