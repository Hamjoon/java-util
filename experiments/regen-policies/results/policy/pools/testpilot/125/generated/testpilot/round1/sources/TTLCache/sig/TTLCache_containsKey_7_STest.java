package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsKey_7_STest {

    @Test
    public void testContainsKey() throws InterruptedException {
        // Create a cache with a short TTL (50 ms)
        TTLCache<String, String> cache = new TTLCache<>(50);
        // Insert a key/value pair
        cache.put("key1", "value1");

        // The key should be present immediately after insertion
        assertTrue("Cache should contain key1 after put", cache.containsKey("key1"));

        // A different key that was never added must not be present
        assertFalse("Cache should not contain an unknown key", cache.containsKey("key2"));

        // Wait longer than the TTL so the entry expires
        Thread.sleep(70);

        // After expiration the key must no longer be reported as present
        assertFalse("Cache should not contain key1 after TTL expires", cache.containsKey("key1"));
    }
}
