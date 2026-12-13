package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_containsKey_9_SBTest {

    @Test
    public void testContainsKey() {
        // Create a small LRU cache with a capacity of 3 entries
        LRUCache<String, Integer> cache = new LRUCache<>(3);

        // Populate the cache with two entries
        cache.put("first", 1);
        cache.put("second", 2);

        // Verify that the keys we just added are reported as present
        assertTrue("Cache should contain key 'first'", cache.containsKey("first"));
        assertTrue("Cache should contain key 'second'", cache.containsKey("second"));

        // Verify that a non‑existent key is reported as absent
        assertFalse("Cache should not contain key 'third' yet", cache.containsKey("third"));

        // Add two more entries, causing the cache to exceed its capacity.
        // This should trigger eviction of the least‑recently‑used entry ("first").
        cache.put("third", 3);
        cache.put("fourth", 4);

        // After eviction, "first" should no longer be present,
        // while the other three keys should be present.
        assertFalse("Cache should have evicted key 'first'", cache.containsKey("first"));
        assertTrue("Cache should still contain key 'second'", cache.containsKey("second"));
        assertTrue("Cache should contain key 'third'", cache.containsKey("third"));
        assertTrue("Cache should contain key 'fourth'", cache.containsKey("fourth"));
    }
}
