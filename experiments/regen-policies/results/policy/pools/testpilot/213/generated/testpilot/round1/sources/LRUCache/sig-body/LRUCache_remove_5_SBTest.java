package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_remove_5_SBTest {

    @Test
    public void testRemove() {
        // Create a small LRU cache and populate it
        LRUCache<Integer, String> cache = new LRUCache<>(3);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Remove an existing key and verify the returned value
        String removed = cache.remove(2);
        assertEquals("two", removed);
        assertFalse(cache.containsKey(2));

        // Removing a non‑existent key should return null
        assertNull(cache.remove(4));

        // Verify the remaining entries are still present and size is correct
        assertEquals(2, cache.size());
        assertEquals("one", cache.get(1));
        assertEquals("three", cache.get(3));
    }
}
