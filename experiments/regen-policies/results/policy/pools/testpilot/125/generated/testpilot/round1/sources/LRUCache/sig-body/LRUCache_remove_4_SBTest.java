package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_remove_4_SBTest {

    @Test
    public void testRemove() {
        // Create a small LRU cache with a capacity of 3 entries
        LRUCache<Integer, String> cache = new LRUCache<>(3);

        // Populate the cache
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Verify initial size
        assertEquals(3, cache.size());

        // Remove an existing key and verify the returned value
        String removed = cache.remove(2);
        assertEquals("two", removed);

        // The key should no longer be present
        assertNull(cache.get(2));

        // Size should have decreased by one
        assertEquals(2, cache.size());

        // Removing a non‑existent key should return null and not affect size
        assertNull(cache.remove(99));
        assertEquals(2, cache.size());
    }
}
