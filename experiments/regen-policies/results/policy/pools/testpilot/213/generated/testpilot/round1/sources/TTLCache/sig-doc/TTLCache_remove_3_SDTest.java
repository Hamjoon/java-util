package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_remove_3_SDTest {

    @Test
    public void testRemove() {
        // Create a TTLCache with a generous TTL so entries don't expire during the test
        TTLCache<String, String> cache = new TTLCache<>(1000L); // 1 second TTL

        // Populate the cache with two entries
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Verify that both entries are present
        assertEquals("value1", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));

        // Remove an existing key and verify the returned value
        String removed = cache.remove("key1");
        assertEquals("value1", removed);

        // The removed key should no longer be in the cache
        assertNull(cache.get("key1"));

        // Removing a non‑existent key should return null
        assertNull(cache.remove("nonexistent"));

        // The other key should remain untouched
        assertEquals("value2", cache.get("key2"));
    }
}
