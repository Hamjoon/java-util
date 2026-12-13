package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsValue_9_STest {

    @Test
    public void testContainsValue() {
        // Create a cache with a modest size and concurrency level.
        // The exact constructor signature may vary; adjust the arguments if necessary.
        ThreadedLRUCacheStrategy cache = new ThreadedLRUCacheStrategy(10, 2);

        // Populate the cache with distinct keys and values.
        cache.put("key1", "alpha");
        cache.put("key2", "beta");
        cache.put("key3", null); // also test handling of a null value

        // Positive checks – the values we inserted should be reported as present.
        assertTrue("Cache should contain value 'alpha'", cache.containsValue("alpha"));
        assertTrue("Cache should contain value 'beta'", cache.containsValue("beta"));
        assertTrue("Cache should contain a null value", cache.containsValue(null));

        // Negative checks – values not inserted must not be reported as present.
        assertFalse("Cache should not contain value 'gamma'", cache.containsValue("gamma"));
        assertFalse("Cache should not contain value 'delta'", cache.containsValue("delta"));
    }
}
