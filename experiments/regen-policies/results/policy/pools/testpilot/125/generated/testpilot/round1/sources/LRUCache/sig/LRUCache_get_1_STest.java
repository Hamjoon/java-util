package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_get_1_STest {

    @Test
    public void testGet() {
        // Create a cache with a maximum size of 2 entries
        LRUCache<String, Integer> cache = new LRUCache<>(2);

        // Populate the cache
        cache.put("first", 1);
        cache.put("second", 2);

        // Verify that a present key returns the correct value
        assertEquals(Integer.valueOf(1), cache.get("first"));

        // Access "first" again to make it most‑recently used
        assertEquals(Integer.valueOf(1), cache.get("first"));

        // Add a third entry, which should cause the least‑recently used entry ("second") to be evicted
        cache.put("third", 3);

        // The evicted entry should now return null
        assertNull(cache.get("second"));

        // The previously accessed entry should still be present
        assertEquals(Integer.valueOf(1), cache.get("first"));

        // The newly added entry should be present as well
        assertEquals(Integer.valueOf(3), cache.get("third"));

        // A key that was never added should also return null
        assertNull(cache.get("nonexistent"));
    }
}
