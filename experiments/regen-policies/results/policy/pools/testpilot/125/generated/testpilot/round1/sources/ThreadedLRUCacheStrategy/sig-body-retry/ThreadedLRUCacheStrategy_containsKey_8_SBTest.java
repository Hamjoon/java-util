package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsKey_8_SBTest {

    @Test
    public void testContainsKey() {
        // Create a cache strategy with a modest maximum size and a single concurrency level.
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(5, 1);

        // The cache should initially report that it does not contain any key.
        assertFalse("Cache should not contain a key that was never added", cache.containsKey("missing"));

        // Add a key/value pair.
        String key = "testKey";
        String value = "testValue";
        cache.put(key, value);

        // Verify that the key is now present.
        assertTrue("Cache should contain the key after it has been put", cache.containsKey(key));

        // Verify that a different key is still not present.
        assertFalse("Cache should not contain a different key", cache.containsKey("anotherKey"));

        // Remove the key and verify that it is no longer present.
        cache.remove(key);
        assertFalse("Cache should not contain the key after removal", cache.containsKey(key));
    }
}
