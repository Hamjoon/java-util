package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class TTLCache_remove_3_SBDUTest {

    @Test
    public void testRemove() {
        // Create a TTLCache with a very long TTL so entries do not expire during the test.
        // The constructor (int ttlMillis) is used in the library; if a different constructor
        // is available in your version, adjust accordingly.
        TTLCache<String, Integer> cache = new TTLCache<>(10_000); // 10 seconds TTL

        // Populate the cache with two entries.
        cache.put("first", 1);
        cache.put("second", 2);

        // Remove an existing key and verify the returned value.
        Integer removedValue = cache.remove("first");
        assertNotNull("Removed value should not be null for existing key", removedValue);
        assertEquals("Removed value should match the original value", Integer.valueOf(1), removedValue);

        // The key should no longer be present.
        assertNull("Key should be absent after removal", cache.get("first"));

        // Removing the same key again should return null.
        assertNull("Second removal of the same key should return null", cache.remove("first"));

        // Removing a key that was never present should also return null.
        assertNull("Removal of a non‑existent key should return null", cache.remove("nonexistent"));

        // Ensure the other entry is still intact.
        assertEquals("Other entry should remain unchanged", Integer.valueOf(2), cache.get("second"));
    }
}
