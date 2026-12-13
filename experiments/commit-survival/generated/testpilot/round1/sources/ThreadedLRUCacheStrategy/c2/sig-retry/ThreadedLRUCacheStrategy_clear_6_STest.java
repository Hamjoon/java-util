package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_clear_6_STest {

    @Test
    public void testClear() {
        // The ThreadedLRUCacheStrategy constructor requires two integer arguments:
        //   - maxEntries: the maximum number of entries the cache can hold
        //   - concurrencyLevel: the number of threads that can concurrently modify the cache
        // For the purpose of this test we use modest values that are sufficient for the
        // operations performed below.
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(10, 2);

        // Populate the cache with a few entries
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Verify that the entries are present and the size reflects them
        assertEquals("Cache should contain two entries before clear", 2, cache.size());
        assertEquals("value1", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));

        // Invoke clear()
        cache.clear();

        // After clear the cache must be empty
        assertEquals("Cache should be empty after clear", 0, cache.size());
        assertNull("Previously stored key1 should be removed after clear", cache.get("key1"));
        assertNull("Previously stored key2 should be removed after clear", cache.get("key2"));

        // The cache should still be usable after a clear
        cache.put("key3", "value3");
        assertEquals("Cache should contain one entry after re‑adding post‑clear", 1, cache.size());
        assertEquals("value3", cache.get("key3"));
    }
}
