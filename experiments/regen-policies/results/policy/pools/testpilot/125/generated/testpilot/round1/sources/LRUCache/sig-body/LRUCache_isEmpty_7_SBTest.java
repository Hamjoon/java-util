package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_isEmpty_7_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a cache with a small capacity.
        LRUCache<String, String> cache = new LRUCache<>(5);

        // Initially the cache must be empty.
        assertTrue("Cache should be empty when first created", cache.isEmpty());

        // Add an entry – the cache should no longer be empty.
        cache.put("key1", "value1");
        assertFalse("Cache should not be empty after a put operation", cache.isEmpty());

        // Remove the entry – the cache should be empty again.
        cache.remove("key1");
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());
    }
}
