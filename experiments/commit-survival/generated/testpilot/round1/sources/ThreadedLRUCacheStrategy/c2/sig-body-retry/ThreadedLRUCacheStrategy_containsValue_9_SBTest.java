package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsValue_9_SBTest {

    @Test
    public void testContainsValue() {
        // Create a cache with a modest capacity and a reasonable concurrency level.
        // The ThreadedLRUCacheStrategy constructor expects both a capacity and a
        // concurrency level (the number of internal segments).  Using explicit type
        // arguments on the constructor avoids the diamond‑operator inference problem.
        ThreadedLRUCacheStrategy<Integer, String> cache =
                new ThreadedLRUCacheStrategy<Integer, String>(10, 4);

        // The cache is initially empty – any value lookup must be false.
        assertFalse("Empty cache should not contain any value", cache.containsValue("any"));

        // Populate the cache with several entries, including a null value.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, null);

        // Positive cases – values that were put into the cache must be reported as present.
        assertTrue("Cache should contain value \"one\"", cache.containsValue("one"));
        assertTrue("Cache should contain value \"two\"", cache.containsValue("two"));
        assertTrue("Cache should contain a null value", cache.containsValue(null));

        // Negative case – a value never added must not be reported as present.
        assertFalse("Cache should not contain value \"three\"", cache.containsValue("three"));

        // Remove an entry and verify that its value is no longer reported.
        cache.remove(1);
        assertFalse("After removal, cache should not contain value \"one\"", cache.containsValue("one"));

        // Ensure other values remain unaffected.
        assertTrue("Cache should still contain value \"two\" after removal of another entry",
                cache.containsValue("two"));
        assertTrue("Cache should still contain the null value after removal of another entry",
                cache.containsValue(null));
    }
}
