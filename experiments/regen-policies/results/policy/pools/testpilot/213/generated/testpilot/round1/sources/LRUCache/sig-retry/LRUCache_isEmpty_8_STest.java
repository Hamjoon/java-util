package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LRUCache_isEmpty_8_STest {

    @Test
    public void testIsEmpty() {
        // Explicitly specify the generic types for the locking strategy
        LRUCache<Integer, String> cache = new LRUCache<>(5,
                new LockingLRUCacheStrategy<Integer, String>());

        // 1. A newly‑created cache must be empty.
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // 2. Adding an entry makes it non‑empty.
        cache.put(1, "one");
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // 3. Removing the only entry restores emptiness.
        cache.remove(1);
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // 4. Adding several entries and then clearing the cache also results in an empty cache.
        cache.put(2, "two");
        cache.put(3, "three");
        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
