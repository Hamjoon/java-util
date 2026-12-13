package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsValue_8_STest {

    @Test
    public void testContainsValue() {
        // Explicitly specify the generic types for the TTLCache constructor
        TTLCache<String, String> cache = new TTLCache<String, String>();

        // Populate the cache with distinct values
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // Positive case: the cache should report a value that is present
        assertTrue("Cache should contain value1", cache.containsValue("value1"));

        // Negative case: a value that was never added must not be reported
        assertFalse("Cache should not contain value3", cache.containsValue("value3"));

        // Remove an entry and verify that its value is no longer reported
        cache.remove("key1");
        assertFalse("Cache should not contain value1 after removal", cache.containsValue("value1"));

        // Verify that null values are handled correctly (if the cache permits them)
        cache.put("nullKey", null);
        assertTrue("Cache should contain a null value after insertion", cache.containsValue(null));

        // Remove the null entry and confirm it disappears from the value set
        cache.remove("nullKey");
        assertFalse("Cache should not contain null after removal", cache.containsValue(null));
    }
}
