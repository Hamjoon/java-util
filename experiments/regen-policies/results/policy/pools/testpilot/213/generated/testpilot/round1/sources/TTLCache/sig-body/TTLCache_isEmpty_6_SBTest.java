package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_isEmpty_6_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a TTLCache with a generous TTL so that expiration does not interfere with the test.
        TTLCache<String, String> cache = new TTLCache<>(10_000L); // 10 seconds TTL

        // 1. Freshly created cache must be empty.
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // 2. After inserting an entry the cache must report non‑empty.
        cache.put("key1", "value1");
        assertFalse("Cache should not be empty after a put operation", cache.isEmpty());

        // 3. Clearing the cache must bring it back to the empty state.
        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
