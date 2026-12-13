package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class TTLCache_remove_3_SUTest {

    @Test
    public void testRemove() throws Exception {
        // Create a cache with a relatively long TTL so entries stay alive for the first part of the test
        TTLCache<String, String> cache = new TTLCache<String, String>(5, TimeUnit.SECONDS);

        // Populate the cache
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Verify normal removal returns the associated value and actually removes the entry
        String removed = cache.remove("key1");
        assertEquals("value1", removed);
        assertFalse("key1 should no longer be present after removal", cache.containsKey("key1"));
        assertEquals("Cache should contain only one entry after removal", 1, cache.size());

        // Removing a non‑existent key should return null and leave the cache unchanged
        assertNull("Removing a missing key must return null", cache.remove("missing"));
        assertEquals("Cache size must stay unchanged after trying to remove a missing key", 1, cache.size());

        // Now test removal of an entry that has already expired
        // Create a cache with a very short TTL (10 ms)
        TTLCache<String, String> shortTTLCache = new TTLCache<String, String>(10, TimeUnit.MILLISECONDS);
        shortTTLCache.put("temp", "tempValue");

        // Wait long enough for the entry to expire
        Thread.sleep(30);

        // The entry should be considered expired; remove should behave as if the key is absent
        assertNull("Removing an expired entry should return null", shortTTLCache.remove("temp"));
        assertFalse("Expired key must not be present after removal attempt", shortTTLCache.containsKey("temp"));
        assertEquals("Cache should be empty after expired entry removal attempt", 0, shortTTLCache.size());
    }
}
