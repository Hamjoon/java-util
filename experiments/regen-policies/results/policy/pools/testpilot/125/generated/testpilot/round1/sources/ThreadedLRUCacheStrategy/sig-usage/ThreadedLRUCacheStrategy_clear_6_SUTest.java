package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_clear_6_SUTest {

    @Test
    public void testClear() {
        // Create a cache instance (using the no‑arg constructor – most implementations provide one)
        ThreadedLRUCacheStrategy cache = new ThreadedLRUCacheStrategy();

        // Populate the cache with a few entries
        cache.put("first", 1);
        cache.put("second", 2);
        cache.put("third", 3);

        // Verify that the entries are present
        assertEquals("Cache should contain three entries before clear()", 3, cache.size());
        assertEquals(Integer.valueOf(1), cache.get("first"));
        assertEquals(Integer.valueOf(2), cache.get("second"));
        assertEquals(Integer.valueOf(3), cache.get("third"));

        // Invoke the method under test
        cache.clear();

        // After clear() the cache must be empty
        assertEquals("Cache should be empty after clear()", 0, cache.size());
        assertNull("Entry 'first' should be removed after clear()", cache.get("first"));
        assertNull("Entry 'second' should be removed after clear()", cache.get("second"));
        assertNull("Entry 'third' should be removed after clear()", cache.get("third"));

        // Ensure the cache can be reused after a clear
        cache.put("newKey", 99);
        assertEquals("Cache should contain one entry after re‑adding post‑clear", 1, cache.size());
        assertEquals(Integer.valueOf(99), cache.get("newKey"));
    }
}
