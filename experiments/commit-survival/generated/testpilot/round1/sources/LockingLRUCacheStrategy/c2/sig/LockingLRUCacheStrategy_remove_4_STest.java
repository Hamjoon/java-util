package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_remove_4_STest {

    @Test
    public void testRemove() {
        // Create a cache with a modest capacity.
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(5);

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

        // Removing a non‑existent key should return null and not affect the cache.
        assertNull("Removing a missing key must return null", cache.remove("missingKey"));
        assertEquals("value2", cache.get("key2"));
    }
}
