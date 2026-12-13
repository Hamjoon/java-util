package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_size_5_SBDTest {

    @Test
    public void testSize() {
        // Create a TTLCache with a generous max size and a long TTL so entries do not expire during the test
        TTLCache<String, String> cache = new TTLCache<>(100, 60_000L); // 60 seconds TTL

        // Initially the cache should be empty
        assertEquals("Cache should be empty initially", 0, cache.size());

        // Add two distinct entries
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        assertEquals("Cache should contain two entries after two puts", 2, cache.size());

        // Adding an entry with an existing key should not increase the size
        cache.put("key1", "newValue1");
        assertEquals("Cache size should remain unchanged when updating an existing key", 2, cache.size());

        // Remove one entry (if the cache supports remove; otherwise clear the cache)
        if (cache instanceof java.util.Map) {
            // TTLCache implements Map, so we can use the Map remove method
            ((java.util.Map<String, String>) cache).remove("key2");
        } else {
            // Fallback: clear the whole cache and re‑populate the remaining entry
            cache.clear();
            cache.put("key1", "newValue1");
        }

        // Verify the size reflects the removal
        assertEquals("Cache should contain one entry after removal", 1, cache.size());

        // Finally, clear the cache and ensure size returns to zero
        cache.clear();
        assertEquals("Cache should be empty after clear()", 0, cache.size());
    }
}
