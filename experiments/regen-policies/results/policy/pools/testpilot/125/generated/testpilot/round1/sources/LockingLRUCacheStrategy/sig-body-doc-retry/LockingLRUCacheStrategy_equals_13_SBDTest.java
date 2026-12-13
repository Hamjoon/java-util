package com.cedarsoftware.util.cache;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_equals_13_SBDTest {

    @Test
    public void testEquals() {
        // The LockingLRUCacheStrategy requires an initial capacity (or max size) argument.
        // Using a modest size that comfortably holds the test entries.
        LockingLRUCacheStrategy<String, Integer> cache1 = new LockingLRUCacheStrategy<>(10);
        cache1.put("one", 1);
        cache1.put("two", 2);

        LockingLRUCacheStrategy<String, Integer> cache2 = new LockingLRUCacheStrategy<>(10);
        cache2.put("one", 1);
        cache2.put("two", 2);

        // Reflexive
        assertTrue("Cache should be equal to itself", cache1.equals(cache1));

        // Symmetric with another identical cache
        assertTrue("Two caches with same entries must be equal", cache1.equals(cache2));
        assertTrue("Equality must be symmetric", cache2.equals(cache1));

        // Equality with a plain Map having the same entries
        Map<String, Integer> plainMap = new HashMap<>();
        plainMap.put("one", 1);
        plainMap.put("two", 2);
        assertTrue("Cache should be equal to a Map with identical entrySet", cache1.equals(plainMap));

        // Inequality with a Map that differs
        Map<String, Integer> differentMap = new HashMap<>();
        differentMap.put("one", 1);
        assertFalse("Cache should not be equal to a Map with a different entrySet", cache1.equals(differentMap));

        // Inequality with a non‑Map object
        Object notAMap = new Object();
        assertFalse("Cache should not be equal to an object that is not a Map", cache1.equals(notAMap));

        // Inequality with a Map that has same keys but different values
        Map<String, Integer> sameKeysDiffValues = new HashMap<>();
        sameKeysDiffValues.put("one", 99);
        sameKeysDiffValues.put("two", 2);
        assertFalse("Cache should not be equal when values differ", cache1.equals(sameKeysDiffValues));
    }
}
