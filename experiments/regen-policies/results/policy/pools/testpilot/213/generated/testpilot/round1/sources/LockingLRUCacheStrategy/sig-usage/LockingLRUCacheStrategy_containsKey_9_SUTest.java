package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsKey_9_SUTest {

    @Test
    public void testContainsKey() {
        // Create a cache with a modest capacity.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // Populate the cache.
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        // Keys that were added must be reported as present.
        assertTrue("Cache should contain key \"one\"", cache.containsKey("one"));
        assertTrue("Cache should contain key \"two\"", cache.containsKey("two"));
        assertTrue("Cache should contain key \"three\"", cache.containsKey("three"));

        // A key that was never added must be reported as absent.
        assertFalse("Cache should not contain key \"four\"", cache.containsKey("four"));

        // Remove a key and verify that it is no longer reported as present.
        cache.remove("two");
        assertFalse("Cache should not contain key \"two\" after removal", cache.containsKey("two"));

        // Verify that null keys are safely handled (should return false, not throw).
        try {
            assertFalse("Cache should not contain a null key", cache.containsKey(null));
        } catch (Exception e) {
            fail("containsKey(null) threw an exception: " + e);
        }
    }
}
