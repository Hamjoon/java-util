package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_size_7_STest {

    @Test
    public void testSize() {
        // Create a cache with a maximum of 3 entries using the default (locking) strategy
        LRUCache<String, Integer> cache = new LRUCache<>(3);

        // Initially the cache should be empty
        assertEquals("Cache should be empty after construction", 0, cache.size());

        // Add three entries – size should increase with each put
        cache.put("one", 1);
        assertEquals(1, cache.size());

        cache.put("two", 2);
        assertEquals(2, cache.size());

        cache.put("three", 3);
        assertEquals(3, cache.size());

        // Adding a fourth entry forces eviction of the least‑recently‑used entry.
        // Size must stay at the configured maximum (3).
        cache.put("four", 4);
        assertEquals("Size should stay at max capacity after eviction", 3, cache.size());

        // Verify that the evicted key ("one") is no longer present
        assertNull("Least‑recently‑used entry should have been evicted", cache.get("one"));
        // The newly added entry must be present
        assertEquals(Integer.valueOf(4), cache.get("four"));

        // Remove an existing entry – size should decrement
        cache.remove("two");
        assertEquals("Size should decrement after removal", 2, cache.size());

        // Clear the cache – size must become zero
        cache.clear();
        assertEquals("Size should be zero after clear()", 0, cache.size());

        // Repeat the test with a different strategy to ensure size logic is strategy‑agnostic
        LRUCache<String, Integer> threadedCache = new LRUCache<>(2,
                new ThreadedLRUCacheStrategy<String, Integer>());
        threadedCache.put("a", 10);
        threadedCache.put("b", 20);
        assertEquals(2, threadedCache.size());

        // Adding a third entry evicts one of the previous two; size stays at 2
        threadedCache.put("c", 30);
        assertEquals(2, threadedCache.size());
    }
}
