package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_size_6_STest {

    @Test
    public void testSize() {
        // Create an LRUCache with a max capacity of 3 using the locking strategy.
        // LockingLRUCacheStrategy requires the cache capacity as a constructor argument.
        LRUCache<String, Integer> cache = new LRUCache<>(3, new LockingLRUCacheStrategy<>(3));

        // Initially the cache should be empty.
        assertEquals("Initial size should be 0", 0, cache.size());

        // Add three entries – size should reflect the number of entries.
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);
        assertEquals("Size after three puts should be 3", 3, cache.size());

        // Adding a fourth entry forces eviction of the least‑recently‑used entry.
        // The size must stay at the configured maximum (3).
        cache.put("four", 4);
        assertEquals("Size after eviction should still be 3", 3, cache.size());

        // Verify that the LRU entry ("one") was evicted.
        assertNull("Entry 'one' should have been evicted", cache.get("one"));
        assertNotNull("Entry 'four' should be present", cache.get("four"));

        // Remove an existing entry and check that size decreases.
        cache.remove("two");
        assertEquals("Size after removing one entry should be 2", 2, cache.size());

        // Clear the cache and verify size returns to zero.
        cache.clear();
        assertEquals("Size after clear should be 0", 0, cache.size());
    }
}
