package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsKey_8_STest {

    @Test
    public void testContainsKey() {
        // Create a cache with a maximum size of 2 entries
        LockingLRUCacheStrategy cache = new LockingLRUCacheStrategy(2);

        // Initially the cache should not contain any keys
        assertFalse("Cache should not contain key 'a' before any put", cache.containsKey("a"));
        assertFalse("Cache should not contain null key before any put", cache.containsKey(null));

        // Put two entries into the cache
        cache.put("a", "valueA");
        cache.put("b", "valueB");

        // Verify that both inserted keys are reported as present
        assertTrue("Cache should contain key 'a' after put", cache.containsKey("a"));
        assertTrue("Cache should contain key 'b' after put", cache.containsKey("b"));

        // A key that was never added must not be reported as present
        assertFalse("Cache should not contain key 'c' (never added)", cache.containsKey("c"));

        // Access 'a' to make it most‑recently used, then add a third entry to trigger eviction
        cache.get("a"); // touch 'a' so it becomes MRU
        cache.put("c", "valueC"); // this should evict the LRU entry, which is now 'b'

        // After eviction, 'b' should no longer be present, while 'a' and 'c' should be
        assertTrue("Cache should still contain key 'a' after eviction", cache.containsKey("a"));
        assertTrue("Cache should contain newly added key 'c'", cache.containsKey("c"));
        assertFalse("Cache should have evicted key 'b' after exceeding capacity", cache.containsKey("b"));

        // Verify that a null key is safely handled (should return false, not throw)
        assertFalse("Cache should not contain a null key", cache.containsKey(null));
    }
}
