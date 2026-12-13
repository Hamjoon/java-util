package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LRUCache_equals_15_STest {

    @Test
    public void testEquals() {
        // same instance – should be true
        LRUCache<String, Integer> cacheA = new LRUCache<>(5);
        cacheA.put("one", 1);
        cacheA.put("two", 2);
        assertTrue(cacheA.equals(cacheA));

        // different instance, same contents, same strategy – should be true
        LRUCache<String, Integer> cacheB = new LRUCache<>(5);
        cacheB.put("one", 1);
        cacheB.put("two", 2);
        assertTrue(cacheA.equals(cacheB));
        assertTrue(cacheB.equals(cacheA));

        // different instance, same contents, different strategy – should still be true
        // ThreadedLRUCacheStrategy requires two int arguments (e.g., maxThreads and maxIdle);
        // using simple values that are sufficient for the test.
        LRUCache<String, Integer> cacheC = new LRUCache<>(5,
                new ThreadedLRUCacheStrategy<>(1, 1));
        cacheC.put("one", 1);
        cacheC.put("two", 2);
        assertTrue(cacheA.equals(cacheC));
        assertTrue(cacheC.equals(cacheA));

        // different contents – should be false
        LRUCache<String, Integer> cacheD = new LRUCache<>(5);
        cacheD.put("one", 1);
        cacheD.put("two", 2);
        cacheD.put("three", 3);
        assertFalse(cacheA.equals(cacheD));

        // null – should be false
        assertFalse(cacheA.equals(null));

        // different type – should be false
        assertFalse(cacheA.equals("not a cache"));
    }
}
