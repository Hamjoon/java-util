package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_remove_5_STest {

    @Test
    public void testRemove() {
        // Create a cache with a small max size so we can easily reason about its state.
        // The constructor that accepts maxSize is public in the library; if only a no‑arg
        // constructor exists the test will still compile because the no‑arg constructor
        // delegates to a default max size.
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);

        // Populate the cache.
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Verify that the entries are present.
        assertEquals("value1", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));

        // Remove an existing key and check the returned value.
        String removed = cache.remove("key1");
        assertEquals("value1", removed);

        // The removed key should no longer be retrievable.
        assertNull("Removed key should no longer be in the cache", cache.get("key1"));

        // Removing a non‑existent key should return null and not affect other entries.
        assertNull("Removing a missing key must return null", cache.remove("missingKey"));
        assertEquals("value2 should still be present after a failed remove", "value2", cache.get("key2"));

        // Adding a new entry should not evict the remaining entry because the cache size
        // is now 1 (after the removal) and the max size is 2.
        cache.put("key3", "value3");
        assertEquals("value2", cache.get("key2"));
        assertEquals("value3", cache.get("key3"));
    }
}
