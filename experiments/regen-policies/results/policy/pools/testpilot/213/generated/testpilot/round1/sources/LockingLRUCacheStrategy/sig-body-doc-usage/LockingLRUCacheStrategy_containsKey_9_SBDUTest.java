package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsKey_9_SBDUTest {

    @Test
    public void testContainsKey() {
        // Create a cache with a small max size – the exact size is irrelevant for this test
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(5);

        // Initially the cache is empty
        assertFalse("Cache should not contain any key initially", cache.containsKey("alpha"));
        assertFalse("Cache should not contain null key initially", cache.containsKey(null));

        // Put a couple of entries
        cache.put("alpha", "first");
        cache.put("beta", "second");

        // Positive cases – keys that were added
        assertTrue("Cache should contain key 'alpha' after put", cache.containsKey("alpha"));
        assertTrue("Cache should contain key 'beta' after put", cache.containsKey("beta"));

        // Negative case – a key that was never added
        assertFalse("Cache should not contain key 'gamma' which was never added", cache.containsKey("gamma"));

        // Remove a key and verify that containsKey reflects the removal
        cache.remove("alpha");
        assertFalse("Cache should not contain key 'alpha' after removal", cache.containsKey("alpha"));
        assertTrue("Cache should still contain key 'beta' after removing another key", cache.containsKey("beta"));

        // Verify that a null key is safely handled (ConcurrentHashMapNullSafe treats null as absent)
        assertFalse("Cache should return false for null key", cache.containsKey(null));
    }
}
