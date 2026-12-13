package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_put_1_STest {

    @Test
    public void testPut() throws Exception {
        // Create a TTLCache with a short time‑to‑live (1 second)
        TTLCache<String, String> cache = new TTLCache<>(1000);

        // First insertion – no previous value should be returned
        String previous = cache.put("key", "value1");
        assertNull("First put should return null", previous);
        assertEquals("value1", cache.get("key"));

        // Second insertion with the same key – should return the previous value
        previous = cache.put("key", "value2");
        assertEquals("Second put should return the previous value", "value1", previous);
        assertEquals("value2", cache.get("key"));

        // Verify that the entry expires after the TTL
        Thread.sleep(1100); // wait longer than the 1‑second TTL
        assertNull("Entry should be expired after TTL", cache.get("key"));
    }
}
