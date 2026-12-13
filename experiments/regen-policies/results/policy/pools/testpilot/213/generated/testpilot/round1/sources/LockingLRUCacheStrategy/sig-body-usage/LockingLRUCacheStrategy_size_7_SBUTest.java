package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_size_7_SBUTest {

    @Test
    public void testSize() {
        // Create a cache with a modest maximum size (the exact value is not important for this test)
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // The cache should start empty
        assertEquals("Initial size should be 0", 0, cache.size());

        // Add three entries and verify the size reflects the number of entries added
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        assertEquals("Size after adding three entries", 3, cache.size());

        // Remove one entry and verify the size decreases accordingly
        cache.remove("two");
        assertEquals("Size after removing one entry", 2, cache.size());

        // Add another entry and verify the size increments again
        cache.put("four", 4);
        assertEquals("Size after adding another entry", 3, cache.size());
    }
}
