package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsKey_9_STest {

    @Test
    public void testContainsKey() {
        // Create a cache with a modest capacity (the exact value is not important for this test)
        // ThreadedLRUCacheStrategy expects both a max size and a concurrency level.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(5, 4);

        // The cache is empty – containsKey must return false
        assertFalse("Empty cache should not contain any key", cache.containsKey("alpha"));

        // Populate the cache
        cache.put("alpha", 1);
        cache.put("beta", 2);

        // Keys that were added must be reported as present
        assertTrue("Cache should contain key 'alpha' after put", cache.containsKey("alpha"));
        assertTrue("Cache should contain key 'beta' after put", cache.containsKey("beta"));

        // A key that was never added must be reported as absent
        assertFalse("Cache should not contain key 'gamma' which was never added", cache.containsKey("gamma"));

        // Remove a key and verify that it is no longer reported as present
        cache.remove("alpha");
        assertFalse("Cache should not contain key 'alpha' after removal", cache.containsKey("alpha"));

        // Verify that a null key does not cause an exception and is reported as absent
        try {
            assertFalse("Cache should not contain a null key", cache.containsKey(null));
        } catch (Exception e) {
            fail("containsKey(null) threw an unexpected exception: " + e);
        }
    }
}
