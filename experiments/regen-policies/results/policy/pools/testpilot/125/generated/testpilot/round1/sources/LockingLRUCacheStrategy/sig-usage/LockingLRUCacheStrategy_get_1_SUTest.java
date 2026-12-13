package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_get_1_SUTest {

    @Test
    public void testGet() {
        // Create a cache strategy with a capacity of 2 entries
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);

        // Populate the cache with two entries
        cache.put("first", 1);
        cache.put("second", 2);

        // Verify that a normal get returns the expected value
        assertEquals(Integer.valueOf(1), cache.get("first"));

        // Access "first" again to make it the most‑recently‑used entry
        cache.get("first");

        // Insert a third entry, which should cause the least‑recently‑used entry ("second") to be evicted
        cache.put("third", 3);

        // The evicted entry must no longer be present
        assertNull("Entry 'second' should have been evicted", cache.get("second"));

        // The still‑present entries must be retrievable
        assertEquals(Integer.valueOf(1), cache.get("first"));
        assertEquals(Integer.valueOf(3), cache.get("third"));
    }
}
