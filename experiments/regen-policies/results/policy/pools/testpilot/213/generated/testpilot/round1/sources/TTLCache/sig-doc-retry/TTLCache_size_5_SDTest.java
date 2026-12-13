package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_size_5_SDTest {

    @Test
    public void testSize() throws InterruptedException {
        // Create a cache with a relatively long TTL so entries stay alive for the first part of the test
        TTLCache<String, String> longTtlCache = new TTLCache<>(1000); // 1 second TTL
        assertEquals("Cache should start empty", 0, longTtlCache.size());

        // Add two entries and verify size reflects the number of stored items
        longTtlCache.put("key1", "value1");
        longTtlCache.put("key2", "value2");
        assertEquals("Cache should contain two entries after two puts", 2, longTtlCache.size());

        // Remove one entry and verify size decreases
        longTtlCache.remove("key1");
        assertEquals("Cache should contain one entry after a removal", 1, longTtlCache.size());

        // Now test that expired entries are no longer counted.
        // Use a very short TTL so the entry expires quickly.
        TTLCache<String, String> shortTtlCache = new TTLCache<>(5); // 5 ms TTL
        shortTtlCache.put("tempKey", "tempValue");
        assertEquals("Cache should contain the newly added entry", 1, shortTtlCache.size());

        // Wait long enough for the entry to expire
        Thread.sleep(20);

        // Access the entry (or any entry) to trigger internal expiration cleanup.
        // The get call will return null for an expired entry and cause the cache to purge it.
        shortTtlCache.get("tempKey");

        // After the cleanup, the size should reflect that the entry has been removed.
        assertEquals("Cache should be empty after the entry has expired", 0, shortTtlCache.size());
    }
}
