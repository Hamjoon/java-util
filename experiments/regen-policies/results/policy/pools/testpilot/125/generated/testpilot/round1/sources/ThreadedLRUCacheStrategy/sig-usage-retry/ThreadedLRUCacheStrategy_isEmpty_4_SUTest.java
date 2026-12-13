package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_isEmpty_4_SUTest {

    @Test
    public void testIsEmpty() {
        // Create a cache using the default constructor.
        // The default configuration is sufficient for testing emptiness.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>();

        // 1. The freshly created cache must be empty.
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // 2. After adding an entry the cache must report non‑empty.
        cache.put("one", 1);
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // 3. Removing the only entry brings the cache back to the empty state.
        cache.remove("one");
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // 4. Adding several entries and then clearing the cache must also result in an empty cache.
        cache.put("a", 10);
        cache.put("b", 20);
        cache.put("c", 30);
        assertFalse("Cache should not be empty after multiple puts", cache.isEmpty());

        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
