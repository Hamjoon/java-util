package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_remove_5_STest {

    @Test
    public void testRemove() {
        // The ThreadedLRUCacheStrategy does not have a zero‑argument constructor.
        // Provide a reasonable initial capacity (e.g., 10) so the cache can be created.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(10);

        // Populate the cache with two entries
        cache.put("first", 10);
        cache.put("second", 20);

        // Verify initial size
        assertEquals("Cache should contain two entries after puts", 2, cache.size());

        // Remove an existing key and verify the returned value
        Integer removedValue = cache.remove("first");
        assertEquals("Removed value should be the one associated with the key",
                     Integer.valueOf(10), removedValue);

        // The removed key must no longer be present
        assertNull("Removed key should no longer be retrievable", cache.get("first"));

        // The other key must still be present and unchanged
        assertEquals("Other key must retain its value",
                     Integer.valueOf(20), cache.get("second"));

        // Size must have decreased by one
        assertEquals("Cache size should reflect removal", 1, cache.size());

        // Removing a non‑existent key should return null and not affect the cache
        assertNull("Removing a missing key should return null", cache.remove("nonexistent"));
        assertEquals("Cache size must stay unchanged after removing missing key", 1, cache.size());
        assertEquals("Existing entry must still be present",
                     Integer.valueOf(20), cache.get("second"));
    }
}
