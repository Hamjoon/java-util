package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_containsKey_9_SUTest {

    @Test
    public void testContainsKey() {
        // Create an LRUCache with a small max size so we can trigger eviction.
        LRUCache<String, Integer> cache = new LRUCache<>(2);

        // Populate the cache.
        cache.put("first", 1);
        cache.put("second", 2);

        // Keys that are present should be reported as such.
        assertTrue("Cache should contain key 'first'", cache.containsKey("first"));
        assertTrue("Cache should contain key 'second'", cache.containsKey("second"));

        // A key that has never been added must not be reported as present.
        assertFalse("Cache should not contain unknown key 'third'", cache.containsKey("third"));

        // Insert a third entry, causing the least‑recently‑used entry to be evicted.
        // Since we have not accessed 'first' after its insertion, it is the LRU.
        cache.put("third", 3);

        // Verify that the LRU entry was evicted.
        assertFalse("Cache should have evicted key 'first' after exceeding capacity", cache.containsKey("first"));
        assertTrue("Cache should still contain key 'second'", cache.containsKey("second"));
        assertTrue("Cache should contain the newly added key 'third'", cache.containsKey("third"));
    }
}
