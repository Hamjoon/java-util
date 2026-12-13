package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LRUCache_clear_5_SUTest {

    @Test
    public void testClear() {
        // Create a small LRUCache with a locking strategy.
        // The LockingLRUCacheStrategy constructor requires the cache capacity,
        // which must match the capacity supplied to the LRUCache itself.
        LRUCache<String, Integer> cache = new LRUCache<>(2,
                new LockingLRUCacheStrategy<String, Integer>(2));

        // Populate the cache
        cache.put("one", 1);
        cache.put("two", 2);

        // Verify the cache is populated
        assertEquals("Cache should contain 2 entries before clear", 2, cache.size());
        assertTrue("Cache should contain key 'one' before clear", cache.containsKey("one"));
        assertTrue("Cache should contain key 'two' before clear", cache.containsKey("two"));
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));

        // Clear the cache
        cache.clear();

        // Verify the cache is empty after clear
        assertEquals("Cache should be empty after clear", 0, cache.size());
        assertFalse("Cache should not contain key 'one' after clear", cache.containsKey("one"));
        assertFalse("Cache should not contain key 'two' after clear", cache.containsKey("two"));
        assertNull("Getting a cleared key should return null", cache.get("one"));
        assertNull("Getting a cleared key should return null", cache.get("two"));

        // Ensure the cache can be reused after clear
        cache.put("three", 3);
        assertEquals("Cache should contain 1 entry after re‑adding", 1, cache.size());
        assertTrue("Cache should contain newly added key 'three'", cache.containsKey("three"));
        assertEquals(Integer.valueOf(3), cache.get("three"));
    }
}
