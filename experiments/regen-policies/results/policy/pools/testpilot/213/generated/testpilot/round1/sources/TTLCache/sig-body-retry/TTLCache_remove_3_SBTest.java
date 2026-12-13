package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_remove_3_SBTest {

    @Test
    public void testRemove() {
        // Create a TTLCache with a modest size and TTL (time‑to‑live) value.
        TTLCache<String, String> cache = new TTLCache<String, String>(10, 1000L);

        // Populate the cache with a known entry.
        String key = "key1";
        String value = "value1";
        cache.put(key, value);

        // Verify the entry is present before removal.
        assertEquals("Entry should be present before removal", value, cache.get(key));

        // Remove the entry and verify the returned value matches the stored one.
        String removed = cache.remove(key);
        assertEquals("Removed value should match the original", value, removed);

        // After removal the key should no longer be in the cache.
        assertNull("Cache should not contain the key after removal", cache.get(key));

        // Removing a non‑existent key should return null.
        assertNull("Removing a missing key should return null", cache.remove("nonexistent"));
    }
}
