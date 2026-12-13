package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_isEmpty_7_STest {

    @Test
    public void testIsEmpty() {
        // Create a cache with a modest capacity and a simple locking strategy.
        LRUCache<Integer, String> cache = new LRUCache<>(5, new LockingLRUCacheStrategy<Integer, String>());

        // 1. Freshly created cache must be empty.
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // 2. After adding an entry the cache must report non‑empty.
        cache.put(1, "one");
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // 3. Removing the only entry restores the empty state.
        cache.remove(1);
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // 4. Adding several entries and then clearing the cache must also result in an empty cache.
        cache.put(2, "two");
        cache.put(3, "three");
        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
