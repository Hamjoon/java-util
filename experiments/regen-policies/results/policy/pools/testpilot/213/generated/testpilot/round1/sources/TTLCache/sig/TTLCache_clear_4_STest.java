package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_clear_4_STest {

    @Test
    public void testClear() {
        // Create a TTLCache with a long TTL so that entries do not expire during the test.
        // The constructor that accepts a TTL in milliseconds is the most common one.
        TTLCache<String, String> cache = new TTLCache<>(5_000L);

        // Populate the cache with a couple of entries.
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Verify that the entries are present before clearing.
        assertEquals("Cache should contain 2 entries before clear()", 2, cache.size());
        assertEquals("value1", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));

        // Invoke the method under test.
        cache.clear();

        // After clear() the cache must be empty and all look‑ups must return null.
        assertEquals("Cache should be empty after clear()", 0, cache.size());
        assertNull("key1 should no longer be present after clear()", cache.get("key1"));
        assertNull("key2 should no longer be present after clear()", cache.get("key2"));
    }
}
