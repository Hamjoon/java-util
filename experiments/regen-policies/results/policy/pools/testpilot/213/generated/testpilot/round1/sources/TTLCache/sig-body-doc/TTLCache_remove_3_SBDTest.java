package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_remove_3_SBDTest {

    @Test
    public void testRemove() {
        // Create a TTLCache with a generous TTL so entries do not expire during the test
        TTLCache<String, String> cache = new TTLCache<>(10_000L); // 10 seconds TTL

        // Populate the cache with a known entry
        String key = "testKey";
        String value = "testValue";
        cache.put(key, value);

        // Verify the entry is present before removal
        assertEquals("Value should be present before removal", value, cache.get(key));

        // Remove the existing key and verify the returned value
        String removedValue = cache.remove(key);
        assertEquals("Removed value must match the original", value, removedValue);

        // After removal the key should no longer be present
        assertNull("Key should be absent after removal", cache.get(key));

        // Attempt to remove a non‑existent key and verify that null is returned
        assertNull("Removing a missing key should return null", cache.remove("missingKey"));
    }
}
