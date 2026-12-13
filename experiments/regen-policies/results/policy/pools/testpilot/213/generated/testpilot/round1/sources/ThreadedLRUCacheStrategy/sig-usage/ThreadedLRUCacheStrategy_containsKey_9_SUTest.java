package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsKey_9_SUTest {

    @Test
    public void testContainsKey() {
        // Create a cache strategy with a modest size limit.
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(10);

        // Initially the cache should not contain any key.
        assertFalse("Cache should not contain a key that was never added", cache.containsKey("missing"));

        // Add a key/value pair.
        cache.put("present", "value");

        // The cache must now report that it contains the added key.
        assertTrue("Cache should contain a key that was added", cache.containsKey("present"));

        // A different key that was not added must still be reported as absent.
        assertFalse("Cache should not contain a key that was not added", cache.containsKey("anotherMissing"));

        // Verify that passing null does not throw and returns false (null keys are not cached).
        try {
            assertFalse("Cache should return false for null key", cache.containsKey(null));
        } catch (Exception e) {
            fail("containsKey(null) should not throw an exception, but threw: " + e);
        }
    }
}
