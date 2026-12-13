package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_containsValue_8_STest {

    @Test
    public void testContainsValue() throws Exception {
        // Create a cache that holds up to 5 entries with a TTL of 200 ms
        TTLCache<String, String> cache = new TTLCache<String, String>(5, 200L);

        // Populate the cache
        cache.put("k1", "v1");
        cache.put("k2", "v2");

        // The values we just inserted must be reported as present
        assertTrue("Cache should contain value 'v1' after insertion", cache.containsValue("v1"));
        assertTrue("Cache should contain value 'v2' after insertion", cache.containsValue("v2"));

        // A value that was never added must not be reported as present
        assertFalse("Cache must not contain a value that was never added", cache.containsValue("missing"));

        // Wait long enough for the entries to expire
        Thread.sleep(250L);

        // Accessing the cache forces it to purge expired entries (implementation detail)
        cache.get("k1");

        // After expiration, the previously stored values must no longer be reported as present
        assertFalse("Expired value 'v1' must no longer be reported as present", cache.containsValue("v1"));
        assertFalse("Expired value 'v2' must no longer be reported as present", cache.containsValue("v2"));
    }
}
