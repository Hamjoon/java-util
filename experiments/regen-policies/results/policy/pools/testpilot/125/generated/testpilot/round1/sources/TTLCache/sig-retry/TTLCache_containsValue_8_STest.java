package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsValue_8_STest {

    @Test
    public void testContainsValue() {
        // Create a TTLCache with a very large TTL so entries effectively never expire for this test
        TTLCache cache = new TTLCache(Long.MAX_VALUE);

        // Populate the cache with several entries, including duplicate values and a null value
        cache.put("key1", 10);
        cache.put("key2", 20);
        cache.put("key3", 10);   // duplicate value
        cache.put("nullKey", null);

        // Positive checks – values that are present
        assertTrue("Cache should contain value 10", cache.containsValue(10));
        assertTrue("Cache should contain value 20", cache.containsValue(20));
        assertTrue("Cache should contain a null value", cache.containsValue(null));

        // Negative check – value that was never added
        assertFalse("Cache should not contain value 30", cache.containsValue(30));

        // Remove one of the duplicate‑value entries and verify the value is still reported as present
        cache.remove("key1");
        assertTrue("Cache should still contain value 10 after removing one key", cache.containsValue(10));

        // Remove the remaining entry that held the duplicate value
        cache.remove("key3");
        assertFalse("Cache should no longer contain value 10 after all keys removed", cache.containsValue(10));

        // Remove the null entry and verify it is no longer reported
        cache.remove("nullKey");
        assertFalse("Cache should no longer contain a null value after removal", cache.containsValue(null));
    }
}
