package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_getCapacity_1_STest {

    @Test
    public void testGetCapacity() {
        // Test default strategy
        int capacity = 10;
        LRUCache<String, Integer> cache = new LRUCache<>(capacity);
        assertEquals("Capacity should match the value supplied to the constructor", capacity, cache.getCapacity());

        // Test with a locking strategy
        LRUCache<String, Integer> lockingCache = new LRUCache<>(capacity,
                new LockingLRUCacheStrategy<String, Integer>());
        assertEquals("Capacity should be preserved when using LockingLRUCacheStrategy",
                capacity, lockingCache.getCapacity());

        // Test with a threaded strategy
        LRUCache<String, Integer> threadedCache = new LRUCache<>(capacity,
                new ThreadedLRUCacheStrategy<String, Integer>());
        assertEquals("Capacity should be preserved when using ThreadedLRUCacheStrategy",
                capacity, threadedCache.getCapacity());
    }
}
