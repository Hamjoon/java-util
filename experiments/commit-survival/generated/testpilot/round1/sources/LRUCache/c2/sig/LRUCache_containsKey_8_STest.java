package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_containsKey_8_STest {

    @Test
    public void testContainsKey() {
        // Create a small LRU cache with a capacity of 3 entries
        LRUCache<String, Integer> cache = new LRUCache<>(3);

        // Populate the cache
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // All inserted keys must be reported as present
        assertTrue(cache.containsKey("a"));
        assertTrue(cache.containsKey("b"));
        assertTrue(cache.containsKey("c"));

        // Access "a" to make it the most‑recently‑used entry
        cache.get("a");

        // Insert a fourth entry, causing the least‑recently‑used entry ("b") to be evicted
        cache.put("d", 4);

        // Verify eviction and presence of the remaining keys
        assertFalse("Key 'b' should have been evicted", cache.containsKey("b"));
        assertTrue("Key 'a' should still be present", cache.containsKey("a"));
        assertTrue("Key 'c' should still be present", cache.containsKey("c"));
        assertTrue("Key 'd' should be present after insertion", cache.containsKey("d"));

        // A key that was never added must not be reported as present
        assertFalse(cache.containsKey("nonexistent"));
    }
}
