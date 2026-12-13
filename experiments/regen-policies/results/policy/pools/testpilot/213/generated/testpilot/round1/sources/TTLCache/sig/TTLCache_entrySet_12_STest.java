package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link TTLCache#entrySet()}.
 */
public class TTLCache_entrySet_12_STest {

    @Test
    public void testEntrySet() throws Exception {
        // Create a cache with a very short TTL (100 ms)
        TTLCache<String, String> cache = new TTLCache<>(100);

        // Populate the cache
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Verify that entrySet initially contains both entries
        Set<Map.Entry<String, String>> initialSet = cache.entrySet();
        assertEquals("Entry set should contain two elements before expiration", 2, initialSet.size());
        assertTrue("Entry set should contain key1/value1",
                initialSet.stream().anyMatch(e -> "key1".equals(e.getKey()) && "value1".equals(e.getValue())));
        assertTrue("Entry set should contain key2/value2",
                initialSet.stream().anyMatch(e -> "key2".equals(e.getKey()) && "value2".equals(e.getValue())));

        // Wait long enough for the entries to expire
        Thread.sleep(150);

        // Access the entrySet again – the cache should have purged expired entries
        Set<Map.Entry<String, String>> afterExpirySet = cache.entrySet();
        assertTrue("Entry set should be empty after entries have expired", afterExpirySet.isEmpty());
    }
}
