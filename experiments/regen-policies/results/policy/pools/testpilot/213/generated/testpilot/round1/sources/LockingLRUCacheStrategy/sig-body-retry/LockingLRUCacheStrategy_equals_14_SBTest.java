package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link LockingLRUCacheStrategy#equals(Object)}.
 */
public class LockingLRUCacheStrategy_equals_14_SBTest {

    /**
     * The {@code LockingLRUCacheStrategy} implementation requires a maximum size to be
     * supplied at construction time.  A modest size (e.g., 10) is sufficient for the
     * equality tests performed here.
     */
    private static final int CACHE_CAPACITY = 10;

    @Test
    public void testEquals() {
        // Create a cache and populate it
        LockingLRUCacheStrategy<String, Integer> cache1 = new LockingLRUCacheStrategy<>(CACHE_CAPACITY);
        cache1.put("a", 1);
        cache1.put("b", 2);

        // 1. Same instance should be equal
        assertTrue("Cache should be equal to itself", cache1.equals(cache1));

        // 2. Equal to a plain Map with the same entries
        Map<String, Integer> plainMap = new HashMap<>();
        plainMap.put("a", 1);
        plainMap.put("b", 2);
        assertTrue("Cache should be equal to a Map with identical entries", cache1.equals(plainMap));

        // 3. Equal to another LockingLRUCacheStrategy with identical entries
        LockingLRUCacheStrategy<String, Integer> cache2 = new LockingLRUCacheStrategy<>(CACHE_CAPACITY);
        cache2.put("a", 1);
        cache2.put("b", 2);
        assertTrue("Two caches with identical entries should be equal", cache1.equals(cache2));

        // 4. Not equal when the other map has different entries
        cache2.put("c", 3);
        assertFalse("Caches with different entries should not be equal", cache1.equals(cache2));

        // 5. Not equal to a non‑Map object
        assertFalse("Cache should not be equal to an object that is not a Map", cache1.equals("not a map"));
    }
}
