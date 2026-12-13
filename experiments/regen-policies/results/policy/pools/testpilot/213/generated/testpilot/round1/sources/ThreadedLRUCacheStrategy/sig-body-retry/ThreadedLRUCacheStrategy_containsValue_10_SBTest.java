package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsValue_10_SBTest {

    @Test
    public void testContainsValue() {
        // Create a small LRU cache (capacity is not important for this test)
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<String, Integer>(5);

        // Populate the cache with a few entries, including a null value
        cache.put("first", 10);
        cache.put("second", 20);
        cache.put("nullValue", null);

        // Positive checks – the values we inserted should be reported as present
        assertTrue("Cache should contain value 10", cache.containsValue(10));
        assertTrue("Cache should contain value 20", cache.containsValue(20));
        assertTrue("Cache should contain a null value", cache.containsValue(null));

        // Negative checks – values that were never added must not be reported as present
        assertFalse("Cache should not contain value 30", cache.containsValue(30));
        assertFalse("Cache should not contain a different null reference", cache.containsValue(new Object()));
    }
}
