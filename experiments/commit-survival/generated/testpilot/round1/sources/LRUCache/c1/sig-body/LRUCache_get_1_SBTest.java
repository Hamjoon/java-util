package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_get_1_SBTest {

    @Test
    public void testGet() {
        // Create a small LRU cache (capacity 2) so we can test eviction.
        LRUCache<Integer, String> cache = new LRUCache<>(2);

        // Populate the cache.
        cache.put(1, "one");
        cache.put(2, "two");

        // Verify that the values can be retrieved.
        assertEquals("one", cache.get(1));
        assertEquals("two", cache.get(2));

        // Access key 1 again to make it the most‑recently‑used entry.
        cache.get(1);

        // Insert a third entry, which should cause the least‑recently‑used (key 2) to be evicted.
        cache.put(3, "three");

        // Key 1 should still be present.
        assertEquals("one", cache.get(1));

        // Key 2 should have been evicted.
        assertNull(cache.get(2));

        // Key 3 should be present.
        assertEquals("three", cache.get(3));
    }
}
