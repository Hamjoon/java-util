package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_isEmpty_7_STest {

    @Test
    public void testIsEmpty() {
        // Create a cache with a small max size – the exact value is not important for the test.
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(5);

        // Initially the cache should be empty.
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // Add an entry and verify that the cache is no longer empty.
        cache.put("key1", "value1");
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // Remove the entry and verify that the cache becomes empty again.
        cache.remove("key1");
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // Add two entries, clear the cache, and verify emptiness.
        cache.put("k2", "v2");
        cache.put("k3", "v3");
        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
