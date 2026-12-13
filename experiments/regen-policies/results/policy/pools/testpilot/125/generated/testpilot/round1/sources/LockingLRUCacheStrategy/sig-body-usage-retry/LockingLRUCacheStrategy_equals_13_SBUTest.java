package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests the {@link LockingLRUCacheStrategy#equals(Object)} implementation.
 *
 * The original test used a Mockito mock which bypassed the constructor,
 * leaving the internal lock field {@code null} and causing a
 * {@code NullPointerException} when {@code equals} attempted to acquire it.
 *
 * This fixed version creates a real instance of {@code LockingLRUCacheStrategy},
 * populates it with entries, and then performs the equality checks.
 */
public class LockingLRUCacheStrategy_equals_13_SBUTest {

    @Test
    public void testEquals() {
        // Create a real cache instance (constructor initializes the internal lock)
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>();

        // Populate the cache with known entries
        cache.put("key1", "value1");
        cache.put("key2", "value2");

        // 1. Equality with another Map that has the same entries
        Map<String, String> sameMap = new HashMap<>();
        sameMap.put("key1", "value1");
        sameMap.put("key2", "value2");
        assertTrue("Cache should be equal to a Map with identical entries",
                cache.equals(sameMap));

        // 2. Inequality with a Map that differs
        Map<String, String> differentMap = new HashMap<>();
        differentMap.put("key1", "value1"); // missing key2
        assertFalse("Cache should not be equal to a Map with different entries",
                cache.equals(differentMap));

        // 3. Inequality when compared to a non‑Map object
        assertFalse("Cache should not be equal to an object that is not a Map",
                cache.equals("not a map"));

        // 4. Reflexivity – the cache must be equal to itself
        assertTrue("Cache should be equal to itself (reflexive property)",
                cache.equals(cache));
    }
}
