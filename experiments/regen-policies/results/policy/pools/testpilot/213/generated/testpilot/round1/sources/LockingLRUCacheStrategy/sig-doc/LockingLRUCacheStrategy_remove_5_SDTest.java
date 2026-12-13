package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_remove_5_SDTest {

    @Test
    public void testRemove() {
        // Create a cache with a modest capacity.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // Populate the cache with two entries.
        cache.put("first", 10);
        cache.put("second", 20);

        // Verify that the entries are present.
        assertEquals(Integer.valueOf(10), cache.get("first"));
        assertEquals(Integer.valueOf(20), cache.get("second"));
        assertEquals(2, cache.size());

        // Remove an existing key and check the returned value.
        Integer removed = cache.remove("first");
        assertEquals(Integer.valueOf(10), removed);

        // The removed key should no longer be in the cache.
        assertNull(cache.get("first"));
        // The other entry must still be present.
        assertEquals(Integer.valueOf(20), cache.get("second"));
        // Size should have decreased by one.
        assertEquals(1, cache.size());

        // Removing a non‑existent key should return null and not affect the cache.
        assertNull(cache.remove("nonexistent"));
        assertEquals(1, cache.size());
        assertEquals(Integer.valueOf(20), cache.get("second"));
    }
}
