package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_remove_4_SBTest {

    @Test
    public void testRemove() {
        // Create a cache with a capacity larger than the number of entries we will use.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // Populate the cache with two entries.
        cache.put("first", 1);
        cache.put("second", 2);

        // Verify that the cache reports the correct size.
        assertEquals(2, cache.size());

        // Remove an existing key and verify the returned value.
        Integer removed = cache.remove("first");
        assertEquals(Integer.valueOf(1), removed);

        // The removed key should no longer be present.
        assertNull(cache.get("first"));

        // The size should have decreased by one.
        assertEquals(1, cache.size());

        // Removing a non‑existent key should return null and not affect the size.
        assertNull(cache.remove("nonexistent"));
        assertEquals(1, cache.size());

        // Remove the remaining entry and verify the cache becomes empty.
        assertEquals(Integer.valueOf(2), cache.remove("second"));
        assertNull(cache.get("second"));
        assertEquals(0, cache.size());
    }
}
