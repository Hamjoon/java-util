package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_remove_3_SBTest {

    @Test
    public void testRemove() {
        // Create a TTLCache with a generous TTL so entries do not expire during the test
        TTLCache<String, String> cache = new TTLCache<>(10_000L); // 10 seconds TTL

        // Populate the cache with two distinct entries
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Remove an existing key and verify the returned value is correct
        String removedValue = cache.remove("key1");
        assertEquals("value1", removedValue);

        // After removal the key should no longer be present
        assertNull("Removed key should no longer be retrievable", cache.get("key1"));

        // Removing a key that does not exist should return null
        assertNull("Removing a non‑existent key must return null", cache.remove("nonexistent"));

        // The other entry must remain untouched
        assertEquals("value2", cache.get("key2"));
    }
}
