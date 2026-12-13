package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_remove_3_SBTest {

    @Test
    public void testRemove() {
        // Create a TTLCache with a modest capacity and a long TTL so entries don't expire during the test
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>(5, 5_000L);

        // Populate the cache with two entries
        cache.put("key1", 100);
        cache.put("key2", 200);

        // Remove an existing key and verify the returned value is correct
        Integer removedValue = cache.remove("key1");
        assertEquals(Integer.valueOf(100), removedValue);

        // The removed key should no longer be present in the cache
        assertNull(cache.get("key1"));

        // The cache size should have decreased by one
        assertEquals(1, cache.size());

        // Attempt to remove a key that is not present; the method should return null
        assertNull(cache.remove("nonexistent"));
    }
}
