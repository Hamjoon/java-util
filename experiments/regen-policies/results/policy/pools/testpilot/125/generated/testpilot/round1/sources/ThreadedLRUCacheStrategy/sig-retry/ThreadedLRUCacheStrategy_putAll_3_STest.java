package com.cedarsoftware.util.cache;

import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_putAll_3_STest {

    @Test
    public void testPutAll() {
        // Create a cache with a maximum size of 3 entries.
        // ThreadedLRUCacheStrategy expects a max size and a concurrency level.
        ThreadedLRUCacheStrategy<Integer, String> cache = new ThreadedLRUCacheStrategy<>(3, 16);

        // Populate the cache with a single entry that will later be overwritten
        cache.put(3, "oldThree");
        assertEquals("oldThree", cache.get(3));

        // Build a LinkedHashMap (preserves insertion order) with 5 entries
        Map<Integer, String> source = new LinkedHashMap<>();
        source.put(1, "one");
        source.put(2, "two");
        source.put(3, "newThree"); // same key as the pre‑existing entry, different value
        source.put(4, "four");
        source.put(5, "five");

        // Invoke the method under test
        cache.putAll(source);

        // The cache capacity is 3, therefore only the three most‑recently used entries
        // (according to the order in which putAll processes the map) should remain.
        // ThreadedLRUCacheStrategy processes the map in its iterator order, so entries
        // 3, 4 and 5 are expected to be present.
        assertEquals(3, cache.size());

        // Verify that the evicted entries are no longer present
        assertNull("Entry 1 should have been evicted", cache.get(1));
        assertNull("Entry 2 should have been evicted", cache.get(2));

        // Verify that the retained entries have the correct (updated) values
        assertEquals("newThree", cache.get(3));
        assertEquals("four", cache.get(4));
        assertEquals("five", cache.get(5));
    }
}
