package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class LRUCache_containsKey_9_STest {

    @Test
    public void testContainsKey() {
        // Create a small LRU cache with a capacity of 3 entries
        LRUCache<String, Integer> cache = new LRUCache<>(3);

        // Populate the cache
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Existing keys must be reported as present
        assertTrue("Cache should contain key \"one\"",   cache.containsKey("one"));
        assertTrue("Cache should contain key \"two\"",   cache.containsKey("two"));
        assertTrue("Cache should contain key \"three\"", cache.containsKey("three"));

        // A key that has never been added must be reported as absent
        assertFalse("Cache should not contain key \"four\"", cache.containsKey("four"));

        // Add a fourth entry – this should evict the least‑recently‑used entry ("one")
        cache.put("four", 4);

        // Verify eviction: "one" is no longer present, others are
        assertFalse("After eviction, cache should not contain key \"one\"", cache.containsKey("one"));
        assertTrue ("Cache should still contain key \"two\"",   cache.containsKey("two"));
        assertTrue ("Cache should still contain key \"three\"", cache.containsKey("three"));
        assertTrue ("Cache should contain newly added key \"four\"", cache.containsKey("four"));
    }
}
