package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_containsValue_9_SBTest {

    @Test
    public void testContainsValue() {
        // Create a small LRU cache with a locking strategy
        LRUCache<Integer, String> cache = new LRUCache<>(3, new LockingLRUCacheStrategy<Integer, String>());

        // Populate the cache
        cache.put(1, "alpha");
        cache.put(2, "beta");
        cache.put(3, null); // store a null value

        // Basic positive checks
        assertTrue("Cache should contain value \"alpha\"", cache.containsValue("alpha"));
        assertTrue("Cache should contain value \"beta\"", cache.containsValue("beta"));
        assertTrue("Cache should contain a null value", cache.containsValue(null));

        // Negative check
        assertFalse("Cache should not contain value \"gamma\"", cache.containsValue("gamma"));

        // Remove an entry and verify the value disappears
        cache.remove(1);
        assertFalse("After removal, cache should not contain \"alpha\"", cache.containsValue("alpha"));

        // Add a fourth entry to trigger eviction (capacity is 3)
        cache.put(4, "delta"); // This should evict the least‑recently‑used entry (key 2 -> "beta")
        assertFalse("After eviction, cache should not contain \"beta\"", cache.containsValue("beta"));
        assertTrue("Cache should still contain \"delta\"", cache.containsValue("delta"));
        assertTrue("Cache should still contain null value", cache.containsValue(null));
    }
}
