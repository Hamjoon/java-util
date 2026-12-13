package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_containsValue_10_SBTest {

    @Test
    public void testContainsValue() {
        // Create a small LRU cache with a capacity of 3 entries.
        LRUCache<Integer, String> cache = new LRUCache<>(3,
                new ThreadedLRUCacheStrategy<Integer, String>());

        // Populate the cache.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // The cache should contain the value "two".
        assertTrue("Cache should contain value \"two\".", cache.containsValue("two"));

        // The cache should not contain a value that was never added.
        assertFalse("Cache should not contain value \"four\".", cache.containsValue("four"));

        // Add a null value and verify that containsValue correctly reports it.
        cache.put(4, null);
        assertTrue("Cache should contain a null value after insertion.", cache.containsValue(null));

        // Adding a fourth entry forces eviction of the least‑recently‑used entry (key 1, value "one").
        cache.put(5, "five");

        // After eviction, the cache must no longer report the evicted value.
        assertFalse("Cache should no longer contain evicted value \"one\".", cache.containsValue("one"));

        // The cache should still contain values that remain.
        assertTrue("Cache should still contain value \"two\" after eviction of another entry.", cache.containsValue("two"));
        assertTrue("Cache should still contain value \"three\" after eviction of another entry.", cache.containsValue("three"));
        assertTrue("Cache should still contain value \"five\" after insertion.", cache.containsValue("five"));
    }
}
