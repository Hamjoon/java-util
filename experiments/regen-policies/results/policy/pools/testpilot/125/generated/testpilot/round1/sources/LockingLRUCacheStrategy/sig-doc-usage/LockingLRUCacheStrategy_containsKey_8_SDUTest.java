package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsKey_8_SDUTest {

    @Test
    public void testContainsKey() {
        // Create a cache with a modest maximum size (the exact value is not important for this test)
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // Populate the cache with a few entries
        cache.put("alpha", 1);
        cache.put("beta", 2);
        cache.put("gamma", 3);

        // Verify that keys that were added are reported as present
        assertTrue("Cache should contain key 'alpha'", cache.containsKey("alpha"));
        assertTrue("Cache should contain key 'beta'", cache.containsKey("beta"));
        assertTrue("Cache should contain key 'gamma'", cache.containsKey("gamma"));

        // Verify that a key that was never added is reported as absent
        assertFalse("Cache should not contain key 'delta'", cache.containsKey("delta"));

        // Remove a key and verify that it is no longer reported as present
        cache.remove("beta");
        assertFalse("Cache should not contain key 'beta' after removal", cache.containsKey("beta"));

        // Verify that passing a null key does not throw and returns false (ConcurrentHashMapNullSafe is null‑safe)
        assertFalse("Cache should not contain a null key", cache.containsKey(null));
    }
}
