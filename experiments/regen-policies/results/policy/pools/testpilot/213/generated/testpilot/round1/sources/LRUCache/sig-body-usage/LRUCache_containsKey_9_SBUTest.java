package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class LRUCache_containsKey_9_SBUTest {

    @Test
    public void testContainsKey() {
        // Create a small LRU cache with a capacity of 2 entries
        LRUCache<String, Integer> cache = new LRUCache<>(2);

        // Initially the cache is empty – containsKey must return false
        assertFalse("Cache should not contain any key initially", cache.containsKey("a"));
        assertFalse("Cache should not contain any key initially", cache.containsKey("b"));

        // Add two entries
        cache.put("a", 1);
        cache.put("b", 2);

        // Both keys are present
        assertTrue("Cache should contain key 'a' after insertion", cache.containsKey("a"));
        assertTrue("Cache should contain key 'b' after insertion", cache.containsKey("b"));

        // Access 'a' to make it most‑recently used
        cache.get("a");

        // Insert a third entry – this should evict the least‑recently used key ('b')
        cache.put("c", 3);

        // Verify eviction behaviour via containsKey
        assertTrue("Key 'a' should still be present after eviction", cache.containsKey("a"));
        assertFalse("Key 'b' should have been evicted", cache.containsKey("b"));
        assertTrue("Key 'c' should be present after insertion", cache.containsKey("c"));
    }
}
