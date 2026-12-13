package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TTLCache_put_1_SDTest {

    @Test
    public void testPut() throws Exception {
        // Create a TTLCache with a very short TTL (50 ms) and a max size of 10 entries.
        TTLCache<String, String> cache = new TTLCache<>(50L, 10);

        // 1. Verify that putting a new key returns null (no previous value)
        String previous = cache.put("key1", "value1");
        assertNull("First put should return null", previous);

        // 2. The value should be immediately retrievable
        assertEquals("value1", cache.get("key1"));

        // 3. Overwrite the same key and verify the previous value is returned
        previous = cache.put("key1", "value2");
        assertEquals("Previous value should be 'value1'", "value1", previous);
        assertEquals("New value should be 'value2'", "value2", cache.get("key1"));

        // 4. Wait for the TTL to expire and verify the entry is gone
        Thread.sleep(120); // longer than the 50 ms TTL
        assertNull("Entry should have expired after TTL", cache.get("key1"));

        // 5. Verify that after expiration a new put works as expected
        previous = cache.put("key1", "value3");
        assertNull("After expiration, put should behave like a fresh insert", previous);
        assertEquals("value3", cache.get("key1"));
    }
}
