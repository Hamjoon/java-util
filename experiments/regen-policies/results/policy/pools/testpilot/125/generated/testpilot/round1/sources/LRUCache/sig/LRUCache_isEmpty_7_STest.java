package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_isEmpty_7_STest {

    @Test
    public void testIsEmpty() {
        // Create a cache with a modest capacity.
        LRUCache<String, Integer> cache = new LRUCache<>(5);

        // Initially the cache must be empty.
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // Add a single entry and verify the cache is no longer empty.
        cache.put("one", 1);
        assertFalse("Cache should not be empty after adding an entry", cache.isEmpty());

        // Remove the entry and confirm the cache returns to the empty state.
        cache.remove("one");
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // Add two entries, clear the cache, and verify emptiness again.
        cache.put("a", 10);
        cache.put("b", 20);
        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
