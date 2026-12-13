package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class LRUCache_putAll_4_SBTest {

    @Test
    public void testPutAll() {
        // Create a cache with a maximum size of 3 entries
        LRUCache<Integer, String> cache = new LRUCache<>(3);

        // Fill the cache to capacity
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Access key 1 to make it the most‑recently used.
        // Order (LRU → MRU) before putAll: 2, 3, 1
        assertEquals("one", cache.get(1));

        // Prepare a map with two new entries
        Map<Integer, String> newEntries = new HashMap<>();
        newEntries.put(4, "four");
        newEntries.put(5, "five");

        // Perform the putAll operation
        cache.putAll(newEntries);

        // After putting two new entries, the cache must still contain only 3 items
        // (its maximum size). The two evicted entries should be the least‑recently used
        // ones: first 2, then 3. The remaining keys should be 1, 4, and 5.
        assertEquals(3, cache.size());

        // Verify that the expected keys are present
        assertTrue(cache.containsKey(1));
        assertTrue(cache.containsKey(4));
        assertTrue(cache.containsKey(5));

        // Verify that the evicted keys are no longer present
        assertFalse(cache.containsKey(2));
        assertFalse(cache.containsKey(3));

        // Verify that the values correspond to the keys
        assertEquals("one",   cache.get(1));
        assertEquals("four",  cache.get(4));
        assertEquals("five",  cache.get(5));

        // Ensure that calling putAll with an empty map does not change the cache
        Map<Integer, String> emptyMap = new HashMap<>();
        cache.putAll(emptyMap);
        assertEquals(3, cache.size());
        assertTrue(cache.containsKey(1));
        assertTrue(cache.containsKey(4));
        assertTrue(cache.containsKey(5));
    }
}
