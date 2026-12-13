package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsValue_8_STest {

    @Test
    public void testContainsValue() {
        // Create a TTLCache with a generous max size and a TTL of 0 (no expiration)
        TTLCache<String, String> cache = new TTLCache<String, String>(10, 0L);

        // 1. Empty cache – should not contain any value
        assertFalse("Empty cache must not contain any value", cache.containsValue("any"));

        // 2. Add a non‑null value and verify detection
        cache.put("key1", "value1");
        assertTrue("Cache should contain the value just added", cache.containsValue("value1"));
        assertFalse("Cache must not report a value that was never added", cache.containsValue("value2"));

        // 3. Add a null value and verify that containsValue correctly handles nulls
        cache.put("key2", null);
        assertTrue("Cache should report that it contains a null value", cache.containsValue(null));

        // 4. Remove the first entry and ensure its value is no longer reported
        cache.remove("key1");
        assertFalse("After removal, the cache must no longer contain the removed value", cache.containsValue("value1"));

        // 5. The null value should still be present
        assertTrue("Null value should still be reported after other removals", cache.containsValue(null));
    }
}
