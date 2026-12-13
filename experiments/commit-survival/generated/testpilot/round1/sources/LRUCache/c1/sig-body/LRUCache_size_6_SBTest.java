package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_size_6_SBTest {

    @Test
    public void testSize() {
        // Create a cache with a maximum of 3 entries
        LRUCache<String, Integer> cache = new LRUCache<>(3);

        // Initially the cache should be empty
        assertEquals("Initial size should be 0", 0, cache.size());

        // Add three entries – size should now be 3
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);
        assertEquals("Size after adding three entries", 3, cache.size());

        // Adding a fourth entry forces eviction of the least‑recently‑used entry.
        // Size must stay at the configured maximum (3)
        cache.put("four", 4);
        assertEquals("Size after evicting LRU entry", 3, cache.size());

        // Verify that the evicted entry is no longer present
        assertFalse("Entry 'one' should have been evicted", cache.containsKey("one"));
        assertTrue("New entry 'four' must be present", cache.containsKey("four"));

        // Remove an existing entry – size should decrease
        cache.remove("two");
        assertEquals("Size after explicit removal", 2, cache.size());

        // Clear the cache – size returns to zero
        cache.clear();
        assertEquals("Size after clear()", 0, cache.size());
    }
}
