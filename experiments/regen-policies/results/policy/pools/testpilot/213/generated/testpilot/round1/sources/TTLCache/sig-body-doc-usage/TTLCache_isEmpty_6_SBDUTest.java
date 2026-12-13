package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class TTLCache_isEmpty_6_SBDUTest {

    @Test
    public void testIsEmpty() throws Exception {
        // Create a TTLCache with a generous TTL so entries do not expire during the test
        TTLCache<String, String> cache = new TTLCache<>(10_000L); // 10 seconds

        // 1. Freshly created cache must be empty
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // 2. After putting an entry the cache must report non‑empty
        cache.put("key", "value");
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // 3. Removing the entry (or clearing) must bring the cache back to empty state
        cache.remove("key");
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // 4. Verify that clear() also results in an empty cache
        cache.put("anotherKey", "anotherValue");
        assertFalse("Cache should not be empty after second put()", cache.isEmpty());
        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
