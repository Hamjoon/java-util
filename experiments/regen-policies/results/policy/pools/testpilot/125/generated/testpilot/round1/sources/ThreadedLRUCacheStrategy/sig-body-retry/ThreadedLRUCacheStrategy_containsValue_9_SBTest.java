package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsValue_9_SBTest {

    @Test
    public void testContainsValue() {
        // Create a small cache with a capacity of 5 entries
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<String, Integer>(5);

        // Populate the cache with a few entries, including a null value
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("nullValue", null);

        // Positive checks – values that are present
        assertTrue("Cache should contain value 1", cache.containsValue(1));
        assertTrue("Cache should contain value 2", cache.containsValue(2));
        assertTrue("Cache should contain a null value", cache.containsValue(null));

        // Negative checks – values that are not present
        assertFalse("Cache should not contain value 3", cache.containsValue(3));
        assertFalse("Cache should not contain a different null reference", cache.containsValue(new Object()));

        // Verify that removal updates the containsValue result
        cache.remove("one");
        assertFalse("Cache should no longer contain value 1 after removal", cache.containsValue(1));
    }
}
