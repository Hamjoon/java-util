package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class LRUCache_containsKey_8_SBTest {

    @Test
    public void testContainsKey() {
        // Create a cache with a maximum of 3 entries
        LRUCache<Integer, String> cache = new LRUCache<>(3);

        // Populate the cache
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Basic containsKey checks
        assertTrue("Cache should contain key 2", cache.containsKey(2));
        assertFalse("Cache should not contain key 4", cache.containsKey(4));

        // Access key 2 to make it more recent (optional, just to be explicit)
        cache.get(2);

        // Add a fourth entry, causing the least‑recently‑used (key 1) to be evicted
        cache.put(4, "four");

        // Verify eviction and presence of new key
        assertFalse("Key 1 should have been evicted", cache.containsKey(1));
        assertTrue("Cache should now contain key 4", cache.containsKey(4));

        // Ensure that other existing keys are still reported correctly
        assertTrue("Cache should still contain key 2", cache.containsKey(2));
        assertTrue("Cache should still contain key 3", cache.containsKey(3));
    }
}
