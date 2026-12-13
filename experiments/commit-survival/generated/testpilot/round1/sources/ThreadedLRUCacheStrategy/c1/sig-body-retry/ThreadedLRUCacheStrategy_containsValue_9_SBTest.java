package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsValue_9_SBTest {

    @Test
    public void testContainsValue() {
        // Create a cache with a reasonable capacity, concurrency level, and a valid cleanup delay.
        // The ThreadedLRUCacheStrategy constructor requires a cleanupDelayMillis of at least 10 ms.
        ThreadedLRUCacheStrategy<Integer, String> cache = new ThreadedLRUCacheStrategy<>(10, 4, 10L);

        // Populate the cache with a few entries.
        cache.put(1, "alpha");
        cache.put(2, "beta");
        cache.put(3, null); // also test a null value

        // Positive checks – values that are present should be reported.
        assertTrue("Cache should contain value \"alpha\"", cache.containsValue("alpha"));
        assertTrue("Cache should contain value \"beta\"", cache.containsValue("beta"));
        assertTrue("Cache should contain a null value", cache.containsValue(null));

        // Negative checks – values that are not present should not be reported.
        assertFalse("Cache should not contain value \"gamma\"", cache.containsValue("gamma"));
        assertFalse("Cache should not contain a non‑null value when only null is stored for a key", cache.containsValue("delta"));

        // Remove a key and verify that its value is no longer reported.
        cache.remove(1);
        assertFalse("After removal, cache should no longer contain value \"alpha\"", cache.containsValue("alpha"));
    }
}
