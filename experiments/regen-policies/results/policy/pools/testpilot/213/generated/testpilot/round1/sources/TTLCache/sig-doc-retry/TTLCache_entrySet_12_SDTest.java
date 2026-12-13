package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class TTLCache_entrySet_12_SDTest {

    @Test
    public void testEntrySet() {
        // Create a cache with a very short TTL (100 ms)
        TTLCache<String, Integer> cache = new TTLCache<>(100L);

        // Populate the cache
        cache.put("first", 1);
        cache.put("second", 2);

        // Verify that entrySet reflects the two inserted mappings
        Set<Map.Entry<String, Integer>> initialSet = cache.entrySet();
        assertEquals("entrySet should contain two entries immediately after puts", 2, initialSet.size());

        boolean hasFirst = initialSet.stream()
                .anyMatch(e -> "first".equals(e.getKey()) && Integer.valueOf(1).equals(e.getValue()));
        boolean hasSecond = initialSet.stream()
                .anyMatch(e -> "second".equals(e.getKey()) && Integer.valueOf(2).equals(e.getValue()));
        assertTrue("entrySet must contain the 'first' mapping", hasFirst);
        assertTrue("entrySet must contain the 'second' mapping", hasSecond);

        // Wait long enough for the entries to expire
        try {
            Thread.sleep(150L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            fail("Test interrupted while sleeping");
        }

        // Force the cache to purge expired entries (TTLCache provides a purge() method)
        cache.purge();

        // After expiration, entrySet should be empty
        Set<Map.Entry<String, Integer>> expiredSet = cache.entrySet();
        assertTrue("entrySet should be empty after entries have expired", expiredSet.isEmpty());
    }
}
