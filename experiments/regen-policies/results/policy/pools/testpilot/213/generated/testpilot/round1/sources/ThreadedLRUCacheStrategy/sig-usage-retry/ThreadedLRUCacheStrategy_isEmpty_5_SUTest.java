package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_isEmpty_5_SUTest {

    @Test
    public void testIsEmpty() {
        // The ThreadedLRUCacheStrategy constructor expects both a maximum size and a concurrency level.
        // The exact concurrency level is not important for this test, so we use a small value (e.g., 1).
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(5, 1);

        // 1. Freshly created cache must be empty.
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // 2. After putting a single entry the cache must report non‑empty.
        cache.put("one", 1);
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // 3. Removing the only entry brings the cache back to the empty state.
        cache.remove("one");
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // 4. Adding multiple entries and then clearing the cache must also result in an empty cache.
        cache.put("a", 10);
        cache.put("b", 20);
        cache.put("c", 30);
        assertFalse("Cache should not be empty after adding several entries", cache.isEmpty());

        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
