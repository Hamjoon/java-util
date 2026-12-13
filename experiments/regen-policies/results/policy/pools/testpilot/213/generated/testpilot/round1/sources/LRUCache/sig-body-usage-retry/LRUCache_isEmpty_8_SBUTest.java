package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_isEmpty_8_SBUTest {

    @Test
    public void testIsEmpty() {
        // Create a cache with a small max size and a threaded strategy.
        // ThreadedLRUCacheStrategy requires two int parameters: the number of
        // worker threads and the cleanup interval (in milliseconds). For this
        // test we use the minimal viable values.
        ThreadedLRUCacheStrategy<String, Integer> strategy = new ThreadedLRUCacheStrategy<>(1, 1);
        LRUCache<String, Integer> cache = new LRUCache<>(3, strategy);

        // Newly‑created cache must be empty.
        assertTrue("Cache should be empty upon creation", cache.isEmpty());

        // After putting an entry the cache must report non‑empty.
        cache.put("one", 1);
        assertFalse("Cache should not be empty after adding an entry", cache.isEmpty());

        // Clearing the cache returns it to the empty state.
        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
