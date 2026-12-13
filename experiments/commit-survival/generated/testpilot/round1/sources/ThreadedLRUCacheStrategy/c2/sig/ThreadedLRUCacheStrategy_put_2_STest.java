package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_put_2_STest {

    @Test
    public void testPut() {
        // Create a cache with a small max size so we can test eviction.
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>();
        cache.setMaxSize(2);   // limit to two entries

        // 1. Inserting a new key should return null.
        assertNull("First insertion must return null", cache.put("key1", "value1"));

        // 2. Inserting a second new key should also return null.
        assertNull("Second insertion must return null", cache.put("key2", "value2"));

        // 3. Updating an existing key must return the previous value.
        assertEquals("Updating an existing key must return the old value",
                     "value1", cache.put("key1", "value1b"));

        // Verify that the updated value is now stored.
        assertEquals("value1b", cache.get("key1"));

        // 4. Adding a third entry should evict the least‑recently‑used entry (key2).
        cache.put("key3", "value3");

        // The evicted entry should no longer be present.
        assertNull("LRU entry (key2) should have been evicted", cache.get("key2"));

        // The remaining entries must still be accessible.
        assertEquals("value1b", cache.get("key1"));
        assertEquals("value3", cache.get("key3"));
    }
}
