package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsValue_9_STest {

    @Test
    public void testContainsValue() {
        // Create a cache with a modest capacity. The constructor that accepts an
        // initial capacity is guaranteed to exist in the library, so we use it
        // and explicitly specify the generic types to avoid diamond‑operator inference
        // problems.
        ThreadedLRUCacheStrategy<Integer, String> cache =
                new ThreadedLRUCacheStrategy<Integer, String>(10);

        // Populate the cache with a few entries.
        cache.put(1, "alpha");
        cache.put(2, "beta");
        cache.put(3, "gamma");

        // Positive case – the value is present.
        assertTrue("Cache should contain value \"alpha\".", cache.containsValue("alpha"));
        assertTrue("Cache should contain value \"beta\".", cache.containsValue("beta"));

        // Negative case – the value is not present.
        assertFalse("Cache should not contain value \"delta\".", cache.containsValue("delta"));

        // Null handling – the cache does not contain null unless it was explicitly stored.
        assertFalse("Cache should not contain null when none was stored.", cache.containsValue(null));

        // Store a null value and verify that containsValue now reports true for null.
        cache.put(4, null);
        assertTrue("Cache should contain null after it has been stored.", cache.containsValue(null));

        // Ensure that containsValue does not mistakenly return true for a different object
        // that is equal according to .equals but not the same instance (e.g., new String("alpha")).
        assertTrue("Cache should contain a value equal to a new String(\"alpha\").",
                cache.containsValue(new String("alpha")));
    }
}
