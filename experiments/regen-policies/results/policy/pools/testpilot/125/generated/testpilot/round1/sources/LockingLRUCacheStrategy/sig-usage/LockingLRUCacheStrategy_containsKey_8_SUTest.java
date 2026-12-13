package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsKey_8_SUTest {

    @Test
    public void testContainsKey() {
        // Create a cache with a modest capacity.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // Initially the cache does not contain any key.
        assertFalse("Cache should not contain a key that was never added.", cache.containsKey("missing"));

        // Add a key/value pair and verify that containsKey reports true.
        cache.put("present", 123);
        assertTrue("Cache should contain a key that was added.", cache.containsKey("present"));

        // Remove the key and verify that containsKey reports false again.
        cache.remove("present");
        assertFalse("Cache should not contain a key after it has been removed.", cache.containsKey("present"));

        // Verify that a null key is safely handled (should return false, not throw).
        assertFalse("Cache.containsKey(null) should safely return false.", cache.containsKey(null));
    }
}
