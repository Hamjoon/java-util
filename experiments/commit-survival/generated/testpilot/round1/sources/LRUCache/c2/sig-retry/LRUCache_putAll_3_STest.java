package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class LRUCache_putAll_3_STest {

    @Test
    public void testPutAll() {
        // Create an LRUCache with a maximum size of 3 using the default threaded strategy
        LRUCache<Integer, String> cache = new LRUCache<>(3,
                new ThreadedLRUCacheStrategy<Integer, String>());

        // Populate the cache with three entries
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Access key 1 to make it the most‑recently used (LRU order: 2,3,1)
        assertEquals("one", cache.get(1));

        // Prepare a map to be added via putAll
        Map<Integer, String> toAdd = new HashMap<>();
        // Update an existing key (2) with a new value
        toAdd.put(2, "TWO");
        // Add two new keys that will exceed the cache capacity
        toAdd.put(4, "four");
        toAdd.put(5, "five");

        // Perform the bulk insertion
        cache.putAll(toAdd);

        // After putAll the cache must still respect its max size of 3.
        // Expected eviction order:
        //   - Before putAll: LRU order was 2 (least), 3, 1 (most)
        //   - putAll updates 2 → makes it most recent → order 3,1,2
        //   - Adding 4 evicts 3 → order 1,2,4
        //   - Adding 5 evicts 1 → order 2,4,5
        assertEquals("Cache size should be limited to its max capacity", 3, cache.size());

        // Verify that the remaining keys are exactly 2, 4 and 5
        assertTrue("Key 2 should be present", cache.containsKey(2));
        assertTrue("Key 4 should be present", cache.containsKey(4));
        assertTrue("Key 5 should be present", cache.containsKey(5));

        // Verify the associated values (including the updated value for key 2)
        assertEquals("Updated value for key 2 should be present", "TWO", cache.get(2));
        assertEquals("Value for key 4 should be present", "four", cache.get(4));
        assertEquals("Value for key 5 should be present", "five", cache.get(5));

        // Ensure that evicted keys are no longer in the cache
        assertFalse("Key 1 should have been evicted", cache.containsKey(1));
        assertFalse("Key 3 should have been evicted", cache.containsKey(3));
    }
}
