package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_get_1_SUTest {

    @Test
    public void testGet() {
        // Create a cache with a small capacity to force eviction
        LRUCache<String, String> cache = new LRUCache<>(2);

        // Populate the cache
        cache.put("a", "alpha");
        cache.put("b", "beta");

        // Verify initial retrieval works
        assertEquals("alpha", cache.get("a"));
        assertEquals("beta",  cache.get("b"));

        // Access "a" again to make it the most‑recently‑used entry
        assertEquals("alpha", cache.get("a"));

        // Insert a third entry, which should evict the least‑recently‑used ("b")
        cache.put("c", "gamma");

        // "b" must have been evicted
        assertNull("Entry 'b' should have been evicted", cache.get("b"));

        // The remaining entries should still be retrievable
        assertEquals("alpha", cache.get("a"));
        assertEquals("gamma", cache.get("c"));

        // A key that was never added should also return null
        assertNull("Non‑existent key should return null", cache.get("nonexistent"));
    }
}
