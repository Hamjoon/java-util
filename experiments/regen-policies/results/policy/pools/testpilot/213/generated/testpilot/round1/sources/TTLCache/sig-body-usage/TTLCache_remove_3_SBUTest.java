package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_remove_3_SBUTest {

    @Test
    public void testRemove() {
        // Create a TTLCache with a generous TTL (1 second) and a modest max size.
        TTLCache<String, String> cache = new TTLCache<>(1000L, 10);

        // Populate the cache with two entries.
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Verify that removing an existing key returns the associated value.
        String removed = cache.remove("key1");
        assertEquals("value1", removed);

        // The removed key should no longer be present.
        assertNull("Removed key should no longer be retrievable", cache.get("key1"));

        // The other key must still be present and unchanged.
        assertEquals("value2", cache.get("key2"));

        // Removing a non‑existent key must return null and must not affect the cache.
        assertNull("Removing a missing key should return null", cache.remove("missingKey"));
        assertEquals("Existing key must remain after a failed remove", "value2", cache.get("key2"));
    }
}
