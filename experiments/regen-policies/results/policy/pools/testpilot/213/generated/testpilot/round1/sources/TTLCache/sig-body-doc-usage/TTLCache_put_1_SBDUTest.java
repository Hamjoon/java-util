package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_put_1_SBDUTest {

    @Test
    public void testPut() throws Exception {
        // Create a cache with a short TTL (100 ms) and a max size of 2 entries
        TTLCache<String, String> cache = new TTLCache<>(100L, 2);

        // 1. First insertion – no previous value should be returned
        assertNull("First put should return null", cache.put("key1", "value1"));
        assertEquals("value1", cache.get("key1"));

        // 2. Replace existing key – previous value should be returned
        assertEquals("Replacing key1 should return the old value", "value1", cache.put("key1", "value2"));
        assertEquals("value2", cache.get("key1"));

        // 3. Fill cache up to maxSize
        assertNull(cache.put("key2", "value2"));
        assertEquals("value2", cache.get("key2"));
        // Cache now contains key1 and key2

        // 4. Insert a third entry – this should evict the least‑recently‑used entry (key1)
        assertNull(cache.put("key3", "value3"));
        assertNull("key1 should have been evicted due to LRU policy", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));
        assertEquals("value3", cache.get("key3"));

        // 5. Verify TTL expiration – create a fresh cache with a very short TTL
        TTLCache<String, String> ttlCache = new TTLCache<>(50L, -1); // -1 = unlimited size
        ttlCache.put("temp", "data");
        assertEquals("data", ttlCache.get("temp"));
        // Wait longer than the TTL
        Thread.sleep(60L);
        assertNull("Entry should have expired after TTL elapsed", ttlCache.get("temp"));
    }
}
