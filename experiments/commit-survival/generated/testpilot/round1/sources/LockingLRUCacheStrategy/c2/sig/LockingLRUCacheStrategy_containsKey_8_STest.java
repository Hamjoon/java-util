package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsKey_8_STest {

    @Test
    public void testContainsKey() {
        // Create a cache with a modest capacity and a backing map.
        // The constructor signature of LockingLRUCacheStrategy is (int maxSize, ConcurrentHashMapNullSafe map).
        // If the library version changes, adjust the parameters accordingly.
        LockingLRUCacheStrategy cache = new LockingLRUCacheStrategy(5, new ConcurrentHashMapNullSafe());

        // Initially the cache should not contain any keys.
        assertFalse("Cache should not contain a key that was never added", cache.containsKey("missing"));

        // Add a key/value pair.
        cache.put("key1", "value1");

        // The cache must now report that it contains the added key.
        assertTrue("Cache should contain the key that was just added", cache.containsKey("key1"));

        // A different key that hasn't been added must still be reported as absent.
        assertFalse("Cache should not contain a different key", cache.containsKey("key2"));

        // Verify that a null key is handled gracefully (the contract of containsKey is to return false for null).
        assertFalse("Cache should return false for a null key", cache.containsKey(null));
    }
}
