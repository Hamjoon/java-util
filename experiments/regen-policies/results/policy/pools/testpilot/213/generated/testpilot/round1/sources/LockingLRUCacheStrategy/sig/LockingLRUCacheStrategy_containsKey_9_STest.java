package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsKey_9_STest {

    @Test
    public void testContainsKey() {
        // Create a cache with a small max size – the exact size is irrelevant for this test
        LockingLRUCacheStrategy cache = new LockingLRUCacheStrategy(5);

        // Initially the cache should not contain any key
        assertFalse("Cache should not contain a key that was never added", cache.containsKey("missing"));

        // Add a couple of entries
        cache.put("first", "value1");
        cache.put("second", "value2");

        // Verify that the newly added keys are reported as present
        assertTrue("Cache should contain key 'first' after put", cache.containsKey("first"));
        assertTrue("Cache should contain key 'second' after put", cache.containsKey("second"));

        // Verify that a different key is still reported as absent
        assertFalse("Cache should not contain key 'third' which was never added", cache.containsKey("third"));

        // Remove one key and ensure it is no longer reported as present
        cache.remove("first");
        assertFalse("Cache should not contain key 'first' after removal", cache.containsKey("first"));
        assertTrue("Cache should still contain key 'second' after removal of another key", cache.containsKey("second"));

        // Null keys are not allowed – the method should simply return false rather than throwing
        try {
            boolean result = cache.containsKey(null);
            assertFalse("containsKey(null) should return false", result);
        } catch (Exception e) {
            fail("containsKey(null) should not throw an exception, but threw: " + e);
        }
    }
}
