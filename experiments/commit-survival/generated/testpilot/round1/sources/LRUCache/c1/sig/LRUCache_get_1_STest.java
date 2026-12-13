package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_get_1_STest {

    @Test
    public void testGet() {
        // Create a cache that can hold only two entries
        LRUCache<String, Integer> cache = new LRUCache<>(2);

        // Populate the cache
        cache.put("a", 1);
        cache.put("b", 2);

        // Verify that a present key returns its value
        assertEquals(Integer.valueOf(1), cache.get("a"));

        // Adding a third entry should evict the least‑recently used entry.
        // Because we accessed "a" just before, "b" is now the LRU and should be evicted.
        cache.put("c", 3);

        // The evicted key must return null
        assertNull(cache.get("b"));

        // The accessed key ("a") must still be present
        assertEquals(Integer.valueOf(1), cache.get("a"));

        // The newly added key must be present as well
        assertEquals(Integer.valueOf(3), cache.get("c"));

        // A key that was never added should also return null
        assertNull(cache.get("nonexistent"));
    }
}
