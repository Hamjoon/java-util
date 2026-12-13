package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_get_1_STest {

    @Test
    public void testGet() {
        // Create an LRU cache with a maximum size of 2 using the locking strategy.
        LRUCache<String, Integer> cache = new LRUCache<>(2,
                new LockingLRUCacheStrategy<String, Integer>());

        // Populate the cache with two entries.
        cache.put("first", 1);
        cache.put("second", 2);

        // Access the first entry to make it the most‑recently‑used.
        Integer v1 = cache.get("first");
        assertEquals("Value for key 'first' should be 1", Integer.valueOf(1), v1);

        // Insert a third entry, which should cause the least‑recently‑used entry ("second") to be evicted.
        cache.put("third", 3);

        // Verify that the evicted entry is no longer present.
        assertNull("Key 'second' should have been evicted", cache.get("second"));

        // Verify that the remaining entries are still accessible.
        assertEquals("Value for key 'first' should still be 1", Integer.valueOf(1), cache.get("first"));
        assertEquals("Value for key 'third' should be 3", Integer.valueOf(3), cache.get("third"));

        // Verify that a non‑existent key returns null.
        assertNull("Non‑existent key should return null", cache.get("nonexistent"));
    }
}
