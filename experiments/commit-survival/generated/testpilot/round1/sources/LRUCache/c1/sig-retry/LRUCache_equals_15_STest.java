package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LRUCache_equals_15_STest {

    @Test
    public void testEquals() {
        // Same instance – should be equal
        LRUCache<String, Integer> cacheA = new LRUCache<>(5);
        assertTrue(cacheA.equals(cacheA));

        // Two caches with identical contents and default strategy – should be equal
        LRUCache<String, Integer> cacheB = new LRUCache<>(5);
        cacheA.put("one", 1);
        cacheA.put("two", 2);
        cacheB.put("one", 1);
        cacheB.put("two", 2);
        assertTrue(cacheA.equals(cacheB));
        assertTrue(cacheB.equals(cacheA));

        // Same contents but different eviction strategy – should still be equal
        LRUCache<String, Integer> cacheC = new LRUCache<>(5, new LockingLRUCacheStrategy<String, Integer>());
        cacheC.put("one", 1);
        cacheC.put("two", 2);
        assertTrue(cacheA.equals(cacheC));
        assertTrue(cacheC.equals(cacheA));

        // Different contents – should not be equal
        LRUCache<String, Integer> cacheD = new LRUCache<>(5);
        cacheD.put("one", 1); // missing the second entry
        assertFalse(cacheA.equals(cacheD));
        assertFalse(cacheD.equals(cacheA));

        // Null comparison – should be false
        assertFalse(cacheA.equals(null));

        // Comparison with an unrelated type – should be false
        assertFalse(cacheA.equals("not a cache"));
    }
}
