package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_size_7_SBTest {

    @Test
    public void testSize() {
        // Create a cache strategy with a reasonable max size.
        // The constructor signature of LockingLRUCacheStrategy is (int maxSize).
        // If the library version changes, adjust the constructor arguments accordingly.
        LockingLRUCacheStrategy cache = new LockingLRUCacheStrategy(10);

        // Initially the cache should be empty.
        assertEquals("Cache should be empty initially", 0, cache.size());

        // Add two distinct entries.
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Verify that size reflects the number of entries added.
        assertEquals("Cache size should be 2 after adding two entries", 2, cache.size());

        // Remove one entry and verify size decreases.
        cache.remove("key1");
        assertEquals("Cache size should be 1 after removing one entry", 1, cache.size());

        // Clear the cache and verify size returns to zero.
        cache.clear();
        assertEquals("Cache size should be 0 after clear()", 0, cache.size());
    }
}
