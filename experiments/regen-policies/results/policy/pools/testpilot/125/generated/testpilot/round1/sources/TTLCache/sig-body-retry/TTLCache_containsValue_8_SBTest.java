package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsValue_8_SBTest {

    @Test
    public void testContainsValue() {
        // Create a TTLCache with a reasonable size and TTL (TTL is not relevant for this test)
        TTLCache<String, String> cache = new TTLCache<String, String>(10, 5_000L);

        // Populate the cache with several entries, including a null value
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        cache.put("key3", null);

        // Positive checks – the values we inserted should be reported as present
        assertTrue("Cache should contain value1", cache.containsValue("value1"));
        assertTrue("Cache should contain value2", cache.containsValue("value2"));
        assertTrue("Cache should contain null value", cache.containsValue(null));

        // Negative checks – values that were never added must not be reported as present
        assertFalse("Cache should not contain an absent value", cache.containsValue("value3"));
        assertFalse("Cache should not contain a different null reference", cache.containsValue(new Object()));
    }
}
