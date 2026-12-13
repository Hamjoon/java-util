package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code equals(Object)} implementation of {@link LockingLRUCacheStrategy}.
 */
public class LockingLRUCacheStrategy_equals_13_SBDUTest {

    @Test
    public void testEquals() {
        // --- Setup two caches with identical contents ---
        LockingLRUCacheStrategy<String, Integer> cacheA = new LockingLRUCacheStrategy<>(5);
        cacheA.put("one", 1);
        cacheA.put("two", 2);

        LockingLRUCacheStrategy<String, Integer> cacheB = new LockingLRUCacheStrategy<>(5);
        cacheB.put("one", 1);
        cacheB.put("two", 2);

        // Same reference -> true
        assertTrue("Cache should be equal to itself", cacheA.equals(cacheA));

        // Different instance but same mappings -> true
        assertTrue("Caches with identical entries should be equal", cacheA.equals(cacheB));

        // Equality is symmetric (Map's equals should also see them as equal)
        assertTrue("Symmetric equality with a standard Map", cacheA.equals((Map<String, Integer>) cacheB));

        // --- Compare with a plain HashMap having the same entries ---
        Map<String, Integer> plainMap = new HashMap<>();
        plainMap.put("one", 1);
        plainMap.put("two", 2);
        assertTrue("Cache should be equal to a Map with the same entries", cacheA.equals(plainMap));

        // Changing the plain map makes them unequal
        plainMap.put("three", 3);
        assertFalse("Cache should not be equal after the other map gains an extra entry", cacheA.equals(plainMap));

        // --- Compare with a Map that has different values for the same keys ---
        Map<String, Integer> diffValueMap = new HashMap<>();
        diffValueMap.put("one", 10);
        diffValueMap.put("two", 2);
        assertFalse("Cache should not be equal when values differ", cacheA.equals(diffValueMap));

        // --- Compare with a non‑Map object ---
        Object notAMap = "I am not a map";
        assertFalse("Cache should not be equal to a non‑Map object", cacheA.equals(notAMap));

        // --- Compare with null ---
        assertFalse("Cache should not be equal to null", cacheA.equals(null));
    }
}
