package com.cedarsoftware.util.cache;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_equals_13_SBTest {

    @Test
    public void testEquals() {
        // create a LockingLRUCacheStrategy with a small capacity; the exact values are not important for equality
        // The constructor of LockingLRUCacheStrategy takes only the maximum size (capacity) as an argument.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);
        cache.put("one", 1);
        cache.put("two", 2);

        // 1. Reflexive: the cache must equal itself
        assertTrue("Cache should be equal to itself", cache.equals(cache));

        // 2. Equality with another Map that has the same entries
        Map<String, Integer> sameEntries = new HashMap<>();
        sameEntries.put("one", 1);
        sameEntries.put("two", 2);
        assertTrue("Cache should be equal to a Map with the same entry set", cache.equals(sameEntries));

        // 3. Inequality with a Map that differs in at least one entry
        Map<String, Integer> differentEntries = new HashMap<>();
        differentEntries.put("one", 1);
        differentEntries.put("two", 99); // different value
        assertFalse("Cache should not be equal to a Map with a different entry set", cache.equals(differentEntries));

        // 4. Inequality with an object that is not a Map
        String notAMap = "I am not a map";
        assertFalse("Cache should not be equal to a non‑Map object", cache.equals(notAMap));
    }
}
