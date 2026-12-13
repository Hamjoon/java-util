package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_isEmpty_5_STest {

    @Test
    public void testIsEmpty() {
        // Create a cache with a modest max size, concurrency level, and a valid cleanup delay.
        // The generic types are arbitrary for this test.
        // cleanupDelayMillis must be at least 10 milliseconds according to the implementation.
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(10, 4, 10L);

        // 1. A newly created cache must be empty.
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // 2. After inserting an entry the cache must report non‑empty.
        cache.put("key1", "value1");
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // 3. Removing the only entry should bring the cache back to empty.
        cache.remove("key1");
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // 4. Adding multiple entries and then clearing the cache must also result in an empty cache.
        cache.put("k2", "v2");
        cache.put("k3", "v3");
        assertFalse("Cache should not be empty after adding multiple entries", cache.isEmpty());

        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
