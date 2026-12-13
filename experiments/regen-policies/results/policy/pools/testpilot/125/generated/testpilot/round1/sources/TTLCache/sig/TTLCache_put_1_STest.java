package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_put_1_STest {

    @Test
    public void testPut() throws InterruptedException {
        // Create a cache with a TTL of 1 second (1000 ms)
        TTLCache<String, String> cache = new TTLCache<>(1000);

        // 1. First insertion – should return null (no previous value)
        assertNull("First put should return null", cache.put("key", "value1"));

        // Verify that the value is stored and can be retrieved
        assertEquals("value1", cache.get("key"));

        // 2. Second insertion with the same key – should return the previous value
        assertEquals("Second put should return the previous value",
                     "value1", cache.put("key", "value2"));

        // Verify that the new value replaces the old one
        assertEquals("value2", cache.get("key"));

        // 3. Let the entry expire and verify that it is removed
        Thread.sleep(1100); // wait longer than the TTL
        assertNull("After TTL expiration the entry should be gone", cache.get("key"));
    }
}
