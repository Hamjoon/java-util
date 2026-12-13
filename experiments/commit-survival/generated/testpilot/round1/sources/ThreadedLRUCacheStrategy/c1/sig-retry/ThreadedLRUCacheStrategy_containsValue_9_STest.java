package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsValue_9_STest {

    @Test
    public void testContainsValue() {
        // The ThreadedLRUCacheStrategy constructor requires a cleanup delay of at least 10 ms.
        // Provide a modest delay (10 ms) together with the cache size and concurrency level.
        ThreadedLRUCacheStrategy cache = new ThreadedLRUCacheStrategy(10, 2, 10L);

        // Populate the cache with distinct keys and values, including a null value.
        cache.put("key1", "alpha");
        cache.put("key2", "beta");
        cache.put("key3", null);

        // Positive checks – the values we inserted should be reported as present.
        assertTrue("Cache should contain value 'alpha'", cache.containsValue("alpha"));
        assertTrue("Cache should contain value 'beta'", cache.containsValue("beta"));
        assertTrue("Cache should contain a null value", cache.containsValue(null));

        // Negative checks – values not inserted must not be reported as present.
        assertFalse("Cache should not contain value 'gamma'", cache.containsValue("gamma"));
        assertFalse("Cache should not contain value 'delta'", cache.containsValue("delta"));
    }
}
