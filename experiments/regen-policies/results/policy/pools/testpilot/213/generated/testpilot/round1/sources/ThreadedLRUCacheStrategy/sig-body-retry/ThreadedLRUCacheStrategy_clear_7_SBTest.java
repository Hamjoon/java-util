package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_clear_7_SBTest {

    @Test
    public void testClear() {
        // Create a cache strategy with a modest capacity and a concurrency level.
        // The ThreadedLRUCacheStrategy constructor requires two int arguments:
        //   1) the maximum number of entries the cache can hold
        //   2) the number of threads (or segments) used for concurrency.
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(10, 2);

        // Populate the cache with a few entries.
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        cache.put("key3", "value3");

        // Verify that the entries are present.
        assertEquals("value1", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));
        assertEquals("value3", cache.get("key3"));

        // Clear the cache.
        cache.clear();

        // After clearing, all previously stored keys should return null.
        assertNull("Cache should return null for key1 after clear()", cache.get("key1"));
        assertNull("Cache should return null for key2 after clear()", cache.get("key2"));
        assertNull("Cache should return null for key3 after clear()", cache.get("key3"));
    }
}
