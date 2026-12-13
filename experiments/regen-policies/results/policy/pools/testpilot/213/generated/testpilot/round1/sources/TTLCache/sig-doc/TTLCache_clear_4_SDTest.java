package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_clear_4_SDTest {

    @Test
    public void testClear() {
        // Create a TTLCache with a generous TTL so entries do not expire during the test
        TTLCache<String, String> cache = new TTLCache<>(10_000L); // 10 seconds TTL

        // Populate the cache with a few entries
        cache.put("one", "1");
        cache.put("two", "2");
        cache.put("three", "3");

        // Verify that the entries are present
        assertEquals("1", cache.get("one"));
        assertEquals("2", cache.get("two"));
        assertEquals("3", cache.get("three"));
        assertFalse(cache.isEmpty());

        // Now clear the cache
        cache.clear();

        // After clear the cache should be empty and all look‑ups should return null
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
        assertNull("Entry 'one' should be removed after clear()", cache.get("one"));
        assertNull("Entry 'two' should be removed after clear()", cache.get("two"));
        assertNull("Entry 'three' should be removed after clear()", cache.get("three"));

        // Adding a new entry after clear should work normally
        cache.put("four", "4");
        assertEquals("4", cache.get("four"));
        assertFalse("Cache should not be empty after adding a new entry", cache.isEmpty());
    }
}
