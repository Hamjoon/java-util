package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_remove_5_SBUTest {

    @Test
    public void testRemove() {
        // Create a cache with a modest capacity (the exact value is not important for this test)
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>();
        cache.setMaxSize(5);               // configure the capacity explicitly

        // Populate the cache with two entries
        cache.put("first", 1);
        cache.put("second", 2);

        // -----------------------------------------------------------------
        // 1. Removing an existing key should return the associated value
        // -----------------------------------------------------------------
        Integer removedValue = cache.remove("first");
        assertEquals("remove() should return the value that was associated with the key",
                     Integer.valueOf(1), removedValue);

        // The key must no longer be present in the cache
        assertNull("After removal, get() must return null for the removed key",
                   cache.get("first"));

        // -----------------------------------------------------------------
        // 2. Removing a non‑existent key must return null and must not affect other entries
        // -----------------------------------------------------------------
        assertNull("remove() on a missing key must return null",
                   cache.remove("missing-key"));
        assertEquals("Other entries must remain untouched",
                     Integer.valueOf(2), cache.get("second"));
    }
}
