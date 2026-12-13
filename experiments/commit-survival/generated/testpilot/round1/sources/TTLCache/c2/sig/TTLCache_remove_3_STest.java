package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_remove_3_STest {

    @Test
    public void testRemove() {
        // Create a TTLCache with a generous TTL so entries do not expire during the test
        TTLCache<String, Integer> cache = new TTLCache<>(1000); // 1000 ms TTL

        // Populate the cache
        cache.put("key1", 10);
        cache.put("key2", 20);

        // Verify initial state
        assertTrue(cache.containsKey("key1"));
        assertTrue(cache.containsKey("key2"));
        assertEquals(Integer.valueOf(10), cache.get("key1"));
        assertEquals(Integer.valueOf(20), cache.get("key2"));

        // Remove an existing key and verify the returned value
        Integer removedValue = cache.remove("key1");
        assertEquals(Integer.valueOf(10), removedValue);

        // The key should no longer be present
        assertFalse(cache.containsKey("key1"));
        assertNull(cache.get("key1"));

        // Removing a non‑existent key should return null and not affect other entries
        Integer nonExistentRemoval = cache.remove("nonexistent");
        assertNull(nonExistentRemoval);
        assertTrue(cache.containsKey("key2"));
        assertEquals(Integer.valueOf(20), cache.get("key2"));
    }
}
