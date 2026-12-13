package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsValue_9_STest {

    @Test
    public void testContainsValue() {
        // Create a cache with a modest capacity.
        ThreadedLRUCacheStrategy cache = new ThreadedLRUCacheStrategy(5);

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
