package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_size_6_SBTest {

    @Test
    public void testSize() {
        // Create a cache strategy with a modest maximum size.
        LockingLRUCacheStrategy<String, Integer> strategy = new LockingLRUCacheStrategy<>(5);

        // Initially the cache should be empty.
        assertEquals("Cache should be empty after construction", 0, strategy.size());

        // Add a couple of entries and verify the size reflects the additions.
        strategy.put("first", 1);
        strategy.put("second", 2);
        assertEquals("Cache size should reflect two inserted entries", 2, strategy.size());

        // Remove one entry and verify the size decreases accordingly.
        strategy.remove("first");
        assertEquals("Cache size should reflect removal of one entry", 1, strategy.size());

        // Clear the cache and ensure the size returns to zero.
        strategy.clear();
        assertEquals("Cache size should be zero after clear()", 0, strategy.size());
    }
}
