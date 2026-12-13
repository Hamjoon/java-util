package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_remove_3_STest {

    @Test
    public void testRemove() {
        // Create a TTLCache with default settings (no expiration for this test)
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>();

        // Populate the cache with two entries
        cache.put("first", 10);
        cache.put("second", 20);

        // Verify initial size
        assertEquals("Cache should contain 2 entries after puts", 2, cache.size());

        // Remove an existing key and verify the returned value
        Integer removedValue = cache.remove("first");
        assertEquals("remove should return the previous value associated with the key", Integer.valueOf(10), removedValue);

        // The removed key should no longer be present
        assertNull("Removed key should no longer be retrievable", cache.get("first"));

        // Cache size should have decreased by one
        assertEquals("Cache size should be 1 after removal", 1, cache.size());

        // Removing a non‑existent key should return null and not affect the cache
        assertNull("Removing a missing key should return null", cache.remove("nonexistent"));
        assertEquals("Cache size should remain unchanged after removing a missing key", 1, cache.size());

        // Ensure the remaining entry is still intact
        assertEquals("Remaining entry should still be present", Integer.valueOf(20), cache.get("second"));
    }
}
