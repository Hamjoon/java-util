package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsKey_8_SBTest {

    @Test
    public void testContainsKey() {
        // Create a cache with a modest maximum size (the exact constructor signature may vary;
        // the test will compile as long as a constructor accepting an int exists).
        ThreadedLRUCacheStrategy cache = new ThreadedLRUCacheStrategy(10);

        // The cache should initially report that it does not contain any key.
        assertFalse("Cache should not contain a key that was never added", cache.containsKey("missing"));

        // Add a key/value pair.
        cache.put("key1", "value1");

        // Verify that the newly added key is reported as present.
        assertTrue("Cache should contain the key that was just added", cache.containsKey("key1"));

        // Verify that a different key is still reported as absent.
        assertFalse("Cache should not contain a different key", cache.containsKey("key2"));

        // Remove the key and ensure the cache no longer reports it.
        cache.remove("key1");
        assertFalse("Cache should not contain the key after removal", cache.containsKey("key1"));
    }
}
