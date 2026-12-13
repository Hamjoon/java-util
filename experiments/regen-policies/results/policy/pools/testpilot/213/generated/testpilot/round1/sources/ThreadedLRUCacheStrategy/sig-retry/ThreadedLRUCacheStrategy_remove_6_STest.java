package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_remove_6_STest {

    @Test
    public void testRemove() {
        // Create a cache with a modest capacity
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<String, Integer>(3);

        // Populate the cache
        assertNull(cache.put("a", 1));   // first insertion returns null
        assertNull(cache.put("b", 2));
        assertNull(cache.put("c", 3));

        // Verify that the values are present
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b"));
        assertEquals(Integer.valueOf(3), cache.get("c"));

        // Remove an existing key and verify the returned value
        Integer removed = cache.remove("b");
        assertEquals(Integer.valueOf(2), removed);

        // The removed key should no longer be present
        assertNull(cache.get("b"));

        // Other keys should remain untouched
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(3), cache.get("c"));

        // Removing a non‑existent key should return null and not affect the cache
        assertNull(cache.remove("nonexistent"));
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(3), cache.get("c"));
    }
}
