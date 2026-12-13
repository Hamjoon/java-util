package com.cedarsoftware.util.cache;

import org.junit.Test;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsValue_10_STest {

    @Test
    public void testContainsValue() {
        // The ThreadedLRUCacheStrategy constructor requires two arguments:
        //   - the maximum number of entries the cache can hold
        //   - the concurrency level (number of segments/threads)
        // For this test a small capacity and a single‑threaded concurrency level are sufficient.
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(5, 1);

        // Populate the cache with several entries, including a null value.
        String keyA = "A";
        String keyB = "B";
        String keyC = "C";

        String valueA = "Alpha";
        String valueB = "Beta";

        cache.put(keyA, valueA);
        cache.put(keyB, valueB);
        cache.put(keyC, null); // explicit null value

        // Positive checks – the values we inserted must be reported as present.
        assertTrue("Cache should contain valueA", cache.containsValue(valueA));
        assertTrue("Cache should contain valueB", cache.containsValue(valueB));
        assertTrue("Cache should contain a null value", cache.containsValue(null));

        // Negative check – a value that was never added must not be reported.
        assertFalse("Cache should not contain an unknown value", cache.containsValue("Gamma"));

        // Remove one entry and verify that its value is no longer reported.
        cache.remove(keyA);
        assertFalse("After removal, cache should not contain valueA", cache.containsValue(valueA));

        // Ensure that removal of a different key does not affect other values.
        assertTrue("Cache should still contain valueB after removing another key", cache.containsValue(valueB));
        assertTrue("Cache should still contain null after removing a different key", cache.containsValue(null));
    }
}
