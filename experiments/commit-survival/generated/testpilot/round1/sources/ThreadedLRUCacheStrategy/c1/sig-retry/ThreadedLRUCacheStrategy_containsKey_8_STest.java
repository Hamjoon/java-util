package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsKey_8_STest {

    @Test
    public void testContainsKey() {
        // Create a cache with a modest max size, concurrency level and a valid cleanup delay.
        // The cleanupDelayMillis argument must be >= 10 ms (the implementation enforces this).
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(10, 4, 10L);

        // Initially the cache should not contain any keys.
        assertFalse("Cache should not contain a key that was never added", cache.containsKey("missing"));

        // Put a key/value pair into the cache.
        cache.put("key1", 100);
        // The cache must now report that it contains the newly added key.
        assertTrue("Cache should contain a key that was just added", cache.containsKey("key1"));

        // Adding a second distinct key should not affect the first key's presence.
        cache.put("key2", 200);
        assertTrue("Cache should still contain the first key after adding another", cache.containsKey("key1"));
        assertTrue("Cache should contain the second key after it is added", cache.containsKey("key2"));

        // Removing the first key should make containsKey return false for it,
        // while the second key should remain present.
        cache.remove("key1");
        assertFalse("Cache should no longer contain a key after it has been removed", cache.containsKey("key1"));
        assertTrue("Cache should still contain other keys that have not been removed", cache.containsKey("key2"));

        // Verify that a null key is handled safely (the implementation is null‑safe;
        // it should simply return false rather than throwing an exception).
        assertFalse("Cache should return false for a null key rather than throwing", cache.containsKey(null));
    }
}
