package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_isEmpty_7_SUTest {

    @Test
    public void testIsEmpty() {
        // Create a cache with a modest maximum size.
        LRUCache<String, Integer> cache = new LRUCache<>(3);

        // A newly‑created cache must be empty.
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // Adding a single entry makes it non‑empty.
        cache.put("one", 1);
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // Removing the entry returns the cache to the empty state.
        cache.remove("one");
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // Fill the cache beyond its capacity to trigger eviction.
        cache.put("a", 10);
        cache.put("b", 20);
        cache.put("c", 30);
        cache.put("d", 40); // This should evict the least‑recently‑used entry.
        assertFalse("Cache should not be empty after multiple puts", cache.isEmpty());

        // Clear the cache entirely.
        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
