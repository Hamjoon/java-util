package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_clear_4_SUTest {

    @Test
    public void testClear() {
        // Arrange: create a cache and populate it with a few entries
        @SuppressWarnings("unchecked")
        TTLCache cache = new TTLCache();
        cache.put("one", "1");
        cache.put("two", "2");
        cache.put("three", "3");

        // Verify the cache is populated
        assertEquals("Cache should contain three entries before clear", 3, cache.size());
        assertEquals("1", cache.get("one"));
        assertEquals("2", cache.get("two"));
        assertEquals("3", cache.get("three"));

        // Act: clear the cache
        cache.clear();

        // Assert: cache is empty and look‑ups return null
        assertEquals("Cache should be empty after clear", 0, cache.size());
        assertNull("Lookup after clear should return null", cache.get("one"));
        assertNull("Lookup after clear should return null", cache.get("two"));
        assertNull("Lookup after clear should return null", cache.get("three"));

        // Additional sanity check: cache can be reused after clear
        cache.put("four", "4");
        assertEquals("Cache should contain one entry after re‑adding", 1, cache.size());
        assertEquals("4", cache.get("four"));
    }
}
