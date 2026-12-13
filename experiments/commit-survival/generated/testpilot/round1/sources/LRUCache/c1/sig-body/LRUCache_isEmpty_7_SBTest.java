package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_isEmpty_7_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a cache with a modest capacity.
        LRUCache<Integer, String> cache = new LRUCache<>(5);

        // 1. The cache should be empty right after construction.
        assertTrue("Cache should be empty immediately after creation", cache.isEmpty());

        // 2. After inserting an entry, the cache must report non‑empty.
        cache.put(1, "one");
        assertFalse("Cache should not be empty after a put operation", cache.isEmpty());

        // 3. Removing the entry (or clearing the cache) should bring it back to the empty state.
        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
