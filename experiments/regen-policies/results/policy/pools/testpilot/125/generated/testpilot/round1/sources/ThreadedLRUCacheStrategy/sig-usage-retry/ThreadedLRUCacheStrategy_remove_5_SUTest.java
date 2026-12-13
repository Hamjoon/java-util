package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_remove_5_SUTest {

    @Test
    public void testRemove() {
        // The ThreadedLRUCacheStrategy constructor expects both a maximum size and a
        // concurrency level (the number of internal segments).  Supplying both arguments
        // resolves the compilation error that occurs when only a single int is provided.
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(3, 1);

        // Populate the cache with two entries.
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Remove an existing key and verify the returned value is the previous mapping.
        String removed = cache.remove("key1");
        assertEquals("value1", removed);

        // The removed key should no longer be present in the cache.
        assertNull("Removed key should no longer be retrievable", cache.get("key1"));

        // The other key must remain untouched.
        assertEquals("value2", cache.get("key2"));

        // Removing a key that is not present should return null.
        assertNull("Removing a non‑existent key should return null", cache.remove("nonexistent"));
    }
}
