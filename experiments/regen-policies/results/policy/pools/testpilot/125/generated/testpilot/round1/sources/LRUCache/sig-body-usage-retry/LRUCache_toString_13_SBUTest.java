package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_toString_13_SBUTest {

    @Test
    public void testToString() {
        // Arrange – create a concrete strategy and an LRUCache that uses it
        final int maxSize = 3;
        LockingLRUCacheStrategy<Integer, String> strategy = new LockingLRUCacheStrategy<>(maxSize);
        LRUCache<Integer, String> cache = new LRUCache<Integer, String>(maxSize, strategy);

        // Act & Assert – the cache's toString must delegate to the strategy's toString
        assertEquals("Initial empty cache", strategy.toString(), cache.toString());

        // Populate the cache and verify delegation again
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        assertEquals("After filling to capacity", strategy.toString(), cache.toString());

        // Add another entry to trigger eviction and verify delegation once more
        cache.put(4, "four");
        assertEquals("After eviction", strategy.toString(), cache.toString());
    }
}
