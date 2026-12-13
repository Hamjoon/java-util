package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsValue_9_STest {

    @Test
    public void testContainsValue() {
        // The ThreadedLRUCacheStrategy constructor requires two integer arguments:
        //   - the maximum number of entries the cache can hold
        //   - the number of segments (concurrency level) used internally.
        // For this test we use a modest capacity and a single segment.
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(5, 1);

        // Populate the cache with distinct keys/values.
        cache.put("key1", "valueA");
        cache.put("key2", "valueB");
        cache.put("key3", null);   // also test handling of null values

        // Positive checks – the values we inserted should be reported as present.
        assertTrue("Cache should contain valueA", cache.containsValue("valueA"));
        assertTrue("Cache should contain valueB", cache.containsValue("valueB"));

        // Negative check – a value that was never added must not be reported.
        assertFalse("Cache should not contain valueC", cache.containsValue("valueC"));

        // Null handling – the cache contains a null value, so containsValue(null) must be true.
        assertTrue("Cache should report containing a null value", cache.containsValue(null));

        // Remove a key and verify that its value is no longer reported.
        cache.remove("key1");
        assertFalse("After removal, cache should not contain valueA", cache.containsValue("valueA"));
    }
}
