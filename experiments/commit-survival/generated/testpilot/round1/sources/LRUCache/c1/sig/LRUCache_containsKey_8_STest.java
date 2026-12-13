package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_containsKey_8_STest {

    @Test
    public void testContainsKey() {
        // Create a small LRU cache with a capacity of 3 entries
        LRUCache<Integer, String> cache = new LRUCache<>(3);

        // Populate the cache
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Verify that existing keys are reported correctly
        assertTrue("Cache should contain key 1", cache.containsKey(1));
        assertTrue("Cache should contain key 2", cache.containsKey(2));
        assertTrue("Cache should contain key 3", cache.containsKey(3));

        // Verify that a non‑existent key is reported as absent
        assertFalse("Cache should not contain key 99", cache.containsKey(99));

        // Access key 2 to make it most‑recently used, then add a new entry
        cache.get(2);               // touch key 2
        cache.put(4, "four");       // this should evict the least‑recently used key (1)

        // After eviction, key 1 should no longer be present, while 2,3,4 should be
        assertFalse("Key 1 should have been evicted", cache.containsKey(1));
        assertTrue("Key 2 should still be present", cache.containsKey(2));
        assertTrue("Key 3 should still be present", cache.containsKey(3));
        assertTrue("Key 4 should be present after insertion", cache.containsKey(4));
    }
}
