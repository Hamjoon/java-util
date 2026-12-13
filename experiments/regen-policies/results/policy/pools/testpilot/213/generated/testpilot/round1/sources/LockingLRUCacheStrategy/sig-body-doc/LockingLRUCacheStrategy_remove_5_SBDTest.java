package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_remove_5_SBDTest {

    @Test
    public void testRemove() {
        // Create a cache with a reasonable capacity
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // Populate the cache
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        // Verify initial size
        assertEquals(3, cache.size());

        // Remove an existing entry and verify the returned value
        Integer removed = cache.remove("two");
        assertEquals(Integer.valueOf(2), removed);

        // The removed key should no longer be present
        assertNull(cache.get("two"));

        // Size should have decreased by one
        assertEquals(2, cache.size());

        // Removing a non‑existent key should return null and not affect size
        assertNull(cache.remove("nonexistent"));
        assertEquals(2, cache.size());

        // Remove remaining entries to ensure the cache can be emptied cleanly
        assertEquals(Integer.valueOf(1), cache.remove("one"));
        assertEquals(Integer.valueOf(3), cache.remove("three"));
        assertEquals(0, cache.size());
    }
}
