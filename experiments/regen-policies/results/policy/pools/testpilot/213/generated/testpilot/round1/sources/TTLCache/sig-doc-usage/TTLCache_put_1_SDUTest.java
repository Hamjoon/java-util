package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class TTLCache_put_1_SDUTest {

    @Test
    public void testPut() throws Exception {
        // Create a cache with a very short TTL (100 ms)
        TTLCache<String, String> cache = new TTLCache<>(100L);

        // First insertion – no previous value should be returned
        String previous = cache.put("key", "value1");
        assertNull("First put should return null", previous);
        assertEquals("value1", cache.get("key"));

        // Second insertion with the same key – should return the previous value
        previous = cache.put("key", "value2");
        assertEquals("Second put should return the previous value", "value1", previous);
        assertEquals("value2", cache.get("key"));

        // Wait long enough for the entry to expire
        Thread.sleep(200L);

        // After expiration the entry should be gone
        assertNull("Entry should be expired and thus return null", cache.get("key"));

        // Putting a new value after expiration should behave like a fresh insert
        previous = cache.put("key", "value3");
        assertNull("Put after expiration should return null", previous);
        assertEquals("value3", cache.get("key"));
    }
}
