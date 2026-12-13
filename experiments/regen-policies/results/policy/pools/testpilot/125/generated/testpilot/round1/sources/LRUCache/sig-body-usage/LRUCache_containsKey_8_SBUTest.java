package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class LRUCache_containsKey_8_SBUTest {

    @Test
    public void testContainsKey() {
        // Create a small LRU cache (max size = 2)
        LRUCache<String, Integer> cache = new LRUCache<>(2);

        // Initially the cache is empty
        assertFalse("Empty cache should not contain any key", cache.containsKey("a"));

        // Put two entries
        cache.put("a", 1);
        cache.put("b", 2);

        // Both keys should be present
        assertTrue("Cache should contain key 'a' after insertion", cache.containsKey("a"));
        assertTrue("Cache should contain key 'b' after insertion", cache.containsKey("b"));
        assertFalse("Cache should not contain unknown key 'c'", cache.containsKey("c"));

        // Access 'a' to make it most‑recently used
        cache.get("a");

        // Insert a third entry, causing eviction of the least‑recently used entry ('b')
        cache.put("c", 3);

        // Verify eviction behaviour via containsKey
        assertTrue("Key 'a' should still be present after eviction", cache.containsKey("a"));
        assertFalse("Key 'b' should have been evicted", cache.containsKey("b"));
        assertTrue("Key 'c' should be present after insertion", cache.containsKey("c"));

        // Finally, check that a null key is handled gracefully (should return false, not throw)
        assertFalse("Cache should not contain a null key", cache.containsKey(null));
    }
}
