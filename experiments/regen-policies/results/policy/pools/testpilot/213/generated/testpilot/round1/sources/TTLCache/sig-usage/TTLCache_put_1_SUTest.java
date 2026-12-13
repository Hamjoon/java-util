package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_put_1_SUTest {

    @Test
    public void testPut() throws InterruptedException {
        // Create a TTLCache with a very short time‑to‑live (10 ms) so we can also verify expiration.
        TTLCache<String, String> cache = new TTLCache<>(10L);

        // 1. First insertion – should return null because the key was not present.
        String previous = cache.put("key", "value1");
        assertNull("First put should return null", previous);
        assertEquals("value1", cache.get("key"));

        // 2. Second insertion with the same key – should return the previous value.
        previous = cache.put("key", "value2");
        assertEquals("Second put should return the previous value", "value1", previous);
        assertEquals("value2", cache.get("key"));

        // 3. Verify that a different key works independently.
        assertNull("Different key should not exist yet", cache.get("other"));
        cache.put("other", "otherValue");
        assertEquals("otherValue", cache.get("other"));

        // 4. Verify expiration: after the TTL has passed the entry should be gone.
        // Sleep longer than the TTL (20 ms) to ensure expiration.
        Thread.sleep(20L);
        assertNull("Entry should have expired after TTL", cache.get("key"));
        assertNull("Other entry should also have expired after TTL", cache.get("other"));
    }
}
