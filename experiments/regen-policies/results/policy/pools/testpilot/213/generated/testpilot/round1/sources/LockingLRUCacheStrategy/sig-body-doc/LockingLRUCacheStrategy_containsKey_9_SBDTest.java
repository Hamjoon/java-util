package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsKey_9_SBDTest {

    @Test
    public void testContainsKey() {
        // Create a cache with a modest maximum size.
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(5);

        // The cache should initially report that it does not contain any key.
        assertFalse("Cache must not contain a key that was never added", cache.containsKey("missing"));

        // Add a key/value pair.
        String key = "myKey";
        String value = "myValue";
        cache.put(key, value);

        // Verify that the key is now reported as present.
        assertTrue("Cache should contain the key after it has been put", cache.containsKey(key));

        // Verify that a different key is still reported as absent.
        assertFalse("Cache should not contain a different key", cache.containsKey("otherKey"));

        // Remove the key and ensure the cache no longer reports it.
        cache.remove(key);
        assertFalse("Cache should not contain the key after removal", cache.containsKey(key));
    }
}
