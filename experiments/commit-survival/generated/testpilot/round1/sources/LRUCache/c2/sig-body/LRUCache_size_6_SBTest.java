package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_size_6_SBTest {

    @Test
    public void testSize() {
        // Create a cache with a maximum of 3 entries.
        LRUCache<Integer, String> cache = new LRUCache<>(3);

        // Initially the cache is empty.
        assertEquals("Empty cache should have size 0", 0, cache.size());

        // Add two entries and verify the size.
        cache.put(1, "one");
        cache.put(2, "two");
        assertEquals("Cache should report size 2 after two puts", 2, cache.size());

        // Add a third entry – cache reaches its capacity.
        cache.put(3, "three");
        assertEquals("Cache should report size 3 after reaching capacity", 3, cache.size());

        // Adding a fourth entry forces eviction of the least‑recently‑used entry.
        cache.put(4, "four");
        assertEquals("Cache size should stay at max capacity (3) after eviction", 3, cache.size());

        // Verify that the evicted entry (key 1) is no longer present.
        assertNull("Least‑recently‑used entry should have been evicted", cache.get(1));
        // Verify that the newly added entry is present.
        assertEquals("Newly added entry should be retrievable", "four", cache.get(4));

        // Clear the cache and ensure size returns to zero.
        cache.clear();
        assertEquals("Cache size should be 0 after clear()", 0, cache.size());
    }
}
