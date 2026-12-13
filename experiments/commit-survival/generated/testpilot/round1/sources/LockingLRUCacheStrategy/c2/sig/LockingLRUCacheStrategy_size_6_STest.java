package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_size_6_STest {

    @Test
    public void testSize() {
        // Create a cache with a maximum of 3 entries
        LockingLRUCacheStrategy cache = new LockingLRUCacheStrategy(3);

        // Initially the cache should be empty
        assertEquals("Cache should be empty initially", 0, cache.size());

        // Add three entries – size should increase accordingly
        cache.put("a", "A");
        assertEquals("Size after one put", 1, cache.size());

        cache.put("b", "B");
        cache.put("c", "C");
        assertEquals("Size after three puts", 3, cache.size());

        // Adding a fourth entry should evict the least‑recently‑used entry
        cache.put("d", "D");
        assertEquals("Size should stay at max capacity after eviction", 3, cache.size());
        // The first entry ("a") should have been evicted
        assertNull("Least‑recently‑used entry should be evicted", cache.get("a"));

        // Remove an existing entry and verify size decreases
        cache.remove("b");
        assertEquals("Size after removal", 2, cache.size());

        // Clear the cache and verify size returns to zero
        cache.clear();
        assertEquals("Size after clear", 0, cache.size());
    }
}
