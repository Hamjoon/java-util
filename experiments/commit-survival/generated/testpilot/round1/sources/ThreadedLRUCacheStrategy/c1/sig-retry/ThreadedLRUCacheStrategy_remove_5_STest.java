package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_remove_5_STest {

    @Test
    public void testRemove() {
        // Create a small LRU cache (max size = 3). The constructor of
        // ThreadedLRUCacheStrategy expects both a max size and a concurrency level.
        ThreadedLRUCacheStrategy<String, Integer> cache =
                new ThreadedLRUCacheStrategy<String, Integer>(3, 1);

        // Populate the cache
        assertNull(cache.put("a", 1));
        assertNull(cache.put("b", 2));
        assertNull(cache.put("c", 3));

        // Verify that the entries are present
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b"));
        assertEquals(Integer.valueOf(3), cache.get("c"));

        // Remove an existing key and verify the returned value
        Integer removed = cache.remove("b");
        assertEquals(Integer.valueOf(2), removed);

        // The removed key should no longer be present
        assertNull(cache.get("b"));

        // Removing a non‑existent key should return null
        assertNull(cache.remove("nonexistent"));

        // Adding a new entry should not evict any of the remaining entries
        // because the cache now has only two items (a and c) after the removal.
        assertNull(cache.put("d", 4));

        // Verify that the cache now contains a, c and d
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(3), cache.get("c"));
        assertEquals(Integer.valueOf(4), cache.get("d"));

        // The cache size should be 3 (max size) – we can infer this by ensuring
        // that adding another entry causes the LRU entry ("a") to be evicted.
        cache.put("e", 5); // This should evict the least‑recently used entry ("a")
        assertNull(cache.get("a"));
        assertEquals(Integer.valueOf(3), cache.get("c"));
        assertEquals(Integer.valueOf(4), cache.get("d"));
        assertEquals(Integer.valueOf(5), cache.get("e"));
    }
}
