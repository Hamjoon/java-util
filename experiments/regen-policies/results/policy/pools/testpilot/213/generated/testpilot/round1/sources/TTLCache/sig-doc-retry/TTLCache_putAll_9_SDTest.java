package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code putAll} method of {@link TTLCache}.
 */
public class TTLCache_putAll_9_SDTest {

    @Test
    public void testPutAll() {
        // Create a cache (default TTL is fine for this test – we are not testing expiration here)
        // TTLCache is not a generic class in this version of the library, so we use the raw type.
        TTLCache cache = new TTLCache();

        // Seed the cache with an initial entry
        cache.put("key1", 10);

        // Prepare a map with new entries, including one that should overwrite the existing entry
        Map<String, Integer> source = new HashMap<>();
        source.put("key2", 20);   // new entry
        source.put("key1", 30);   // should replace the existing value for "key1"

        // Invoke the method under test
        cache.putAll(source);

        // Verify that the cache now contains exactly the entries from the source map
        assertEquals("Cache should contain exactly two entries after putAll", 2, cache.size());
        assertEquals("Value for key1 should be overwritten by putAll", Integer.valueOf(30), cache.get("key1"));
        assertEquals("Value for key2 should be added by putAll", Integer.valueOf(20), cache.get("key2"));
    }
}
