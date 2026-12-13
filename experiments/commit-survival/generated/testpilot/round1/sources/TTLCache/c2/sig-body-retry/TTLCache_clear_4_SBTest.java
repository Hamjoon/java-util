package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_clear_4_SBTest {

    @Test
    public void testClear() {
        // Create a TTLCache with a modest capacity and a long TTL so entries do not expire during the test
        // Use the raw type because TTLCache in this version is not generic.
        TTLCache cache = new TTLCache(10, 60_000L); // 60 seconds TTL

        // Populate the cache with a couple of entries
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Verify that the entries are present
        assertEquals("value1", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));
        assertEquals(2, cache.size());

        // Invoke clear()
        cache.clear();

        // After clear the cache must be empty and all previous keys must be missing
        assertEquals(0, cache.size());
        assertNull(cache.get("key1"));
        assertNull(cache.get("key2"));

        // The cache should be usable again after being cleared
        cache.put("key3", "value3");
        assertEquals(1, cache.size());
        assertEquals("value3", cache.get("key3"));
    }
}
