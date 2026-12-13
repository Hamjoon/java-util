package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_size_6_STest {

    @Test
    public void testSize() {
        // Create a cache with a maximum size of 3 using the default strategy
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        assertEquals("New cache should be empty", 0, cache.size());

        // Add three entries – size should grow to 3
        cache.put("one", 1);
        assertEquals(1, cache.size());

        cache.put("two", 2);
        cache.put("three", 3);
        assertEquals("Cache should be at its max capacity", 3, cache.size());

        // Adding a fourth entry should evict the least‑recently‑used entry,
        // leaving the size unchanged (still 3)
        cache.put("four", 4);
        assertEquals("Size should stay at max capacity after eviction", 3, cache.size());

        // Verify that the evicted key is no longer present
        assertNull("Least‑recently‑used entry should have been evicted", cache.get("one"));

        // Remove an entry explicitly – size should decrease
        cache.remove("two");
        assertEquals("Size should decrease after explicit removal", 2, cache.size());

        // Clear the cache – size should become zero
        cache.clear();
        assertEquals("Size should be zero after clear()", 0, cache.size());

        // Repeat the same scenario using a different cache strategy
        LRUCache<String, Integer> lockingCache = new LRUCache<>(2,
                new LockingLRUCacheStrategy<String, Integer>());
        assertEquals(0, lockingCache.size());

        lockingCache.put("a", 10);
        lockingCache.put("b", 20);
        assertEquals(2, lockingCache.size());

        // Adding a third entry forces eviction; size stays at 2
        lockingCache.put("c", 30);
        assertEquals(2, lockingCache.size());
        assertNull("Entry 'a' should have been evicted by the locking strategy", lockingCache.get("a"));
    }
}
