package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_isEmpty_4_STest {

    @Test
    public void testIsEmpty() {
        // Create a cache using the default constructor (capacity is not relevant for this test).
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>();

        // 1. Freshly created cache must be empty.
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // 2. After inserting an entry the cache must report non‑empty.
        cache.put("key1", "value1");
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // 3. Removing the only entry should bring the cache back to empty.
        cache.remove("key1");
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // 4. Adding several entries and then clearing the cache must also result in an empty cache.
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        cache.put("k3", "v3");
        assertFalse("Cache should not be empty after multiple puts()", cache.isEmpty());

        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
