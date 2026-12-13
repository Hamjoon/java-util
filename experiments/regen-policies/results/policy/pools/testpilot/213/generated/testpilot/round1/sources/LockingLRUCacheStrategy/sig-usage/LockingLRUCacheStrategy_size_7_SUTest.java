package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_size_7_SUTest {

    @Test
    public void testSize() {
        // Create a cache with a small max size to trigger eviction.
        LockingLRUCacheStrategy cache = new LockingLRUCacheStrategy(3);

        // Initially the cache should be empty.
        assertEquals("Cache should start empty", 0, cache.size());

        // Add three entries – size should reflect the number of entries.
        cache.put("one", 1);
        assertEquals("Size after one put", 1, cache.size());

        cache.put("two", 2);
        cache.put("three", 3);
        assertEquals("Size after three puts (within capacity)", 3, cache.size());

        // Adding a fourth entry should evict the least‑recently‑used entry,
        // keeping the size at the configured maximum.
        cache.put("four", 4);
        assertEquals("Size after eviction (capacity 3)", 3, cache.size());

        // Verify that the evicted key is no longer present.
        assertNull("Evicted entry should be gone", cache.get("one"));

        // Remove an existing entry and verify size decreases.
        cache.remove("two");
        assertEquals("Size after explicit removal", 2, cache.size());

        // Clear the cache and verify size returns to zero.
        cache.clear();
        assertEquals("Size after clear", 0, cache.size());
    }
}
