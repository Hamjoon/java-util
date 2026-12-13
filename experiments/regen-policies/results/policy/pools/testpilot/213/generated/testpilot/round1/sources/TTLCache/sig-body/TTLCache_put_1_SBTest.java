package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_put_1_SBTest {

    @Test
    public void testPut() {
        // Create a cache with a TTL of 1 second and a maximum size of 2 entries.
        TTLCache<String, String> cache = new TTLCache<>(1000L, 2);

        // First insertion – no previous value should be returned.
        assertNull("First put should return null (no previous value)", cache.put("a", "valueA"));
        // Second insertion – still no previous value.
        assertNull("Second put should return null (no previous value)", cache.put("b", "valueB"));

        // Verify that both entries are present.
        assertEquals("valueA", cache.get("a"));
        assertEquals("valueB", cache.get("b"));

        // Insert a third entry, which exceeds maxSize (2). The least‑recently‑used entry ("a") must be evicted.
        assertNull("Third put should return null (no previous value for key 'c')", cache.put("c", "valueC"));
        assertNull("Entry 'a' should have been evicted due to LRU policy", cache.get("a"));
        assertEquals("valueB", cache.get("b"));
        assertEquals("valueC", cache.get("c"));

        // Update an existing key and verify that the old value is returned.
        assertEquals("valueB", cache.put("b", "newValueB"));
        assertEquals("newValueB", cache.get("b"));
    }
}
