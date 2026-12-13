package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_equals_15_STest {

    @Test
    public void testEquals() {
        // Two caches with same capacity and same entries should be equal
        LRUCache<Integer, String> cacheA = new LRUCache<>(3);
        cacheA.put(1, "one");
        cacheA.put(2, "two");
        LRUCache<Integer, String> cacheB = new LRUCache<>(3);
        cacheB.put(1, "one");
        cacheB.put(2, "two");
        assertTrue("Caches with identical content and capacity must be equal", cacheA.equals(cacheB));

        // Different capacity – should not be equal even if entries match
        LRUCache<Integer, String> cacheDiffSize = new LRUCache<>(4);
        cacheDiffSize.put(1, "one");
        cacheDiffSize.put(2, "two");
        assertFalse("Caches with different capacities must not be equal", cacheA.equals(cacheDiffSize));

        // Same capacity but different entries – should not be equal
        LRUCache<Integer, String> cacheDiffContent = new LRUCache<>(3);
        cacheDiffContent.put(1, "one");
        cacheDiffContent.put(2, "different");
        assertFalse("Caches with different content must not be equal", cacheA.equals(cacheDiffContent));

        // Equality must be false when compared with null
        assertFalse("Cache must not be equal to null", cacheA.equals(null));

        // Equality must be false when compared with an object of another type
        assertFalse("Cache must not be equal to an object of a different class", cacheA.equals("not a cache"));

        // Different eviction strategy – should not be equal
        LRUCache<Integer, String> cacheLockingA = new LRUCache<>(3, new LockingLRUCacheStrategy<Integer, String>());
        cacheLockingA.put(1, "one");
        cacheLockingA.put(2, "two");
        assertFalse("Caches with different strategies must not be equal", cacheA.equals(cacheLockingA));

        // Same strategy and same entries – should be equal
        LRUCache<Integer, String> cacheLockingB = new LRUCache<>(3, new LockingLRUCacheStrategy<Integer, String>());
        cacheLockingB.put(1, "one");
        cacheLockingB.put(2, "two");
        assertTrue("Caches with identical strategy and content must be equal", cacheLockingA.equals(cacheLockingB));
    }
}
