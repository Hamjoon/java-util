package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TTLCache_put_1_SUTest {

    @Test
    public void testPut() throws Exception {
        // Create a TTLCache with a very short time‑to‑live (500 ms)
        TTLCache<String, String> cache = new TTLCache<>(500L);

        // 1. Put a new key – should return null (no previous value)
        String previous = cache.put("key1", "value1");
        assertNull("First put should return null", previous);
        assertEquals("value1", cache.get("key1"));

        // 2. Overwrite the same key – should return the old value
        previous = cache.put("key1", "value2");
        assertEquals("Previous value should be returned on overwrite", "value1", previous);
        assertEquals("value2", cache.get("key1"));

        // 3. Verify that the entry expires after the TTL
        Thread.sleep(600L); // wait longer than the 500 ms TTL
        assertNull("Entry should have expired after TTL", cache.get("key1"));

        // 4. Ensure that putting after expiration works as a fresh insert
        previous = cache.put("key1", "value3");
        assertNull("After expiration, put should behave like a fresh insert", previous);
        assertEquals("value3", cache.get("key1"));
    }
}
