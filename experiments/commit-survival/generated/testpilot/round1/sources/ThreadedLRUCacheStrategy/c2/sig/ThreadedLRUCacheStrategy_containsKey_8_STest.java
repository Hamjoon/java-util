package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_containsKey_8_STest {

    @Test
    public void testContainsKey() {
        // Create a cache with a small max size to trigger eviction.
        ThreadedLRUCacheStrategy cache = new ThreadedLRUCacheStrategy(2);

        // Initially the cache should not contain any key.
        assertFalse("Cache should not contain a key that was never added", cache.containsKey("missing"));

        // Add first entry and verify presence.
        cache.put("key1", "value1");
        assertTrue("Cache should contain key1 after insertion", cache.containsKey("key1"));
        assertFalse("Cache should not contain key2 yet", cache.containsKey("key2"));

        // Add second entry and verify both are present.
        cache.put("key2", "value2");
        assertTrue("Cache should contain key1 after second insertion", cache.containsKey("key1"));
        assertTrue("Cache should contain key2 after insertion", cache.containsKey("key2"));

        // Add third entry – this should cause the least‑recently‑used entry (key1) to be evicted.
        cache.put("key3", "value3");
        assertFalse("Cache should have evicted key1 due to LRU policy", cache.containsKey("key1"));
        assertTrue("Cache should still contain key2", cache.containsKey("key2"));
        assertTrue("Cache should contain the newly added key3", cache.containsKey("key3"));

        // Verify that a null key is handled gracefully (should return false, not throw).
        assertFalse("Cache should return false for a null key", cache.containsKey(null));
    }
}
