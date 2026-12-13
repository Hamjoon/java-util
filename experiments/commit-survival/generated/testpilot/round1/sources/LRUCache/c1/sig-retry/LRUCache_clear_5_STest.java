package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_clear_5_STest {

    @Test
    public void testClear() {
        // Create a small LRUCache with a locking strategy
        LRUCache<String, Integer> cache = new LRUCache<>(5,
                new LockingLRUCacheStrategy<String, Integer>());

        // Populate the cache
        cache.put("one", 1);
        cache.put("two", 2);

        // Verify that the entries are present
        assertEquals("Cache should contain two entries before clear", 2, cache.size());
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));

        // Clear the cache
        cache.clear();

        // After clear the cache must be empty
        assertEquals("Cache should be empty after clear", 0, cache.size());
        assertNull("Entry 'one' should be absent after clear", cache.get("one"));
        assertNull("Entry 'two' should be absent after clear", cache.get("two"));

        // The cache should still be usable after being cleared
        cache.put("three", 3);
        assertEquals("Cache should accept new entries after clear", 1, cache.size());
        assertEquals(Integer.valueOf(3), cache.get("three"));
    }
}
