package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class TTLCache_remove_3_SBTest {

    @Test
    public void testRemove() {
        // Create a TTLCache with a generous TTL (1 second) and a modest max size.
        TTLCache<String, String> cache = new TTLCache<>(1000L, 10);

        // Populate the cache with two distinct entries.
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Verify that the entries are present before removal.
        assertEquals("value1", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));

        // Remove the first key and check the returned value.
        String removedValue = cache.remove("key1");
        assertEquals("value1", removedValue);

        // After removal, the key should no longer be present.
        assertNull(cache.get("key1"));

        // The second entry must remain untouched.
        assertEquals("value2", cache.get("key2"));

        // Attempt to remove a key that does not exist; should return null.
        assertNull(cache.remove("nonexistent"));
    }
}
