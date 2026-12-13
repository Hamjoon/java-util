package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_get_2_SBUTest {

    @Test
    public void testGet() {
        // Normal (non‑expired) retrieval
        TTLCache<String, String> cache = new TTLCache<>(5, 200); // 200 ms TTL
        cache.put("key1", "value1");
        assertEquals("value1", cache.get("key1"));

        // Missing key returns null
        assertNull(cache.get("nonexistent"));

        // Expired entry should be removed and return null
        TTLCache<String, String> shortLivedCache = new TTLCache<>(5, 10); // 10 ms TTL
        shortLivedCache.put("temp", "gone");
        // Wait long enough for the entry to expire
        try {
            Thread.sleep(30);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        assertNull("Expired entry must return null", shortLivedCache.get("temp"));
    }
}
