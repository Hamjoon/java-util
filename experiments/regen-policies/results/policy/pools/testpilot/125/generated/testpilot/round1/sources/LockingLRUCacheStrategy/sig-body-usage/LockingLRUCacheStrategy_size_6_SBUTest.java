package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_size_6_SBUTest {

    @Test
    public void testSize() {
        // Create a cache strategy with a modest maximum size.
        // The constructor that accepts an int (max size) is the one used by the library.
        LockingLRUCacheStrategy<String, Integer> strategy = new LockingLRUCacheStrategy<>(5);

        // The cache should start empty.
        assertEquals("Cache should be empty initially", 0, strategy.size());

        // Add a couple of entries and verify the size reflects them.
        strategy.put("one", 1);
        strategy.put("two", 2);
        assertEquals("Cache size after two puts", 2, strategy.size());

        // Remove one entry and check the size decreases.
        strategy.remove("one");
        assertEquals("Cache size after removal", 1, strategy.size());

        // Clear the cache and ensure the size returns to zero.
        strategy.clear();
        assertEquals("Cache size after clear", 0, strategy.size());
    }
}
