package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class TTLCache_put_1_SBUTest {

    @Test
    public void testPut() throws Exception {
        // Create a cache with a TTL of 200 ms and a maximum size of 2 entries.
        TTLCache<String, String> cache = new TTLCache<>(200L, 2);

        // 1. Insert first entry – expect no previous value.
        assertNull("First insertion should return null", cache.put("key1", "value1"));
        assertEquals("value1", cache.get("key1"));
        assertEquals(1, cache.size());

        // 2. Insert second entry – still no eviction.
        assertNull("Second insertion should return null", cache.put("key2", "value2"));
        assertEquals("value2", cache.get("key2"));
        assertEquals(2, cache.size());

        // 3. Insert a third entry – cache size limit is 2, so LRU (key1) must be evicted.
        assertNull("Third insertion should return null (new key)", cache.put("key3", "value3"));
        assertEquals(2, cache.size());
        assertNull("Least‑recently‑used entry (key1) should have been evicted", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));
        assertEquals("value3", cache.get("key3"));

        // 4. Update an existing entry – should return the old value.
        assertEquals("value2", cache.put("key2", "newValue2"));
        assertEquals("newValue2", cache.get("key2"));
        assertEquals(2, cache.size());

        // 5. Verify TTL expiration: wait longer than the TTL and ensure entries disappear.
        Thread.sleep(300L); // longer than the 200 ms TTL
        assertNull("Entry should have expired after TTL elapsed (key2)", cache.get("key2"));
        assertNull("Entry should have expired after TTL elapsed (key3)", cache.get("key3"));
        assertEquals(0, cache.size());
    }
}
