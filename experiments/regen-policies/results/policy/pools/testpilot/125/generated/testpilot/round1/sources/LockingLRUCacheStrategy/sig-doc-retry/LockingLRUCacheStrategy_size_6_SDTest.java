package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_size_6_SDTest {

    @Test
    public void testSize() {
        // Create a thread‑safe map that the cache strategy will wrap.
        ConcurrentHashMapNullSafe<String, String> map = new ConcurrentHashMapNullSafe<>();

        // The cache strategy is constructed with the backing map and a maximum size.
        // NOTE: The constructor for LockingLRUCacheStrategy expects the map first,
        // then the maximum size (int). Swapping the arguments fixes the compilation error.
        LockingLRUCacheStrategy<String, String> strategy = new LockingLRUCacheStrategy<>(map, 5);

        // Initially the cache is empty.
        assertEquals("Cache should be empty after construction", 0, strategy.size());

        // Add a couple of entries directly to the backing map.
        map.put("key1", "value1");
        map.put("key2", "value2");

        // The size method should now reflect the two entries.
        assertEquals("Cache size should reflect two entries", 2, strategy.size());

        // Remove one entry and verify the size updates accordingly.
        map.remove("key1");
        assertEquals("Cache size should reflect one remaining entry", 1, strategy.size());

        // Clear the map completely and ensure size returns to zero.
        map.clear();
        assertEquals("Cache size should be zero after clearing", 0, strategy.size());
    }
}
