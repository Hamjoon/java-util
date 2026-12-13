package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_clear_4_SUTest {

    @Test
    public void testClear() {
        // Create a TTLCache with a generous TTL so entries do not expire during the test
        TTLCache<String, String> cache = new TTLCache<>(10_000L); // 10 seconds TTL

        // Populate the cache with a few entries
        cache.put("one", "1");
        cache.put("two", "2");
        cache.put("three", "3");

        // Verify that the entries are present
        assertEquals("Cache should contain 3 entries before clear", 3, cache.size());
        assertEquals("1", cache.get("one"));
        assertEquals("2", cache.get("two"));
        assertEquals("3", cache.get("three"));

        // Invoke clear()
        cache.clear();

        // After clear, the cache must be empty
        assertEquals("Cache should be empty after clear", 0, cache.size());
        assertNull("Entry 'one' should be null after clear", cache.get("one"));
        assertNull("Entry 'two' should be null after clear", cache.get("two"));
        assertNull("Entry 'three' should be null after clear", cache.get("three"));

        // Ensure the cache can still be used after being cleared
        cache.put("four", "4");
        assertEquals("Cache should contain 1 entry after adding post‑clear", 1, cache.size());
        assertEquals("4", cache.get("four"));
    }
}
