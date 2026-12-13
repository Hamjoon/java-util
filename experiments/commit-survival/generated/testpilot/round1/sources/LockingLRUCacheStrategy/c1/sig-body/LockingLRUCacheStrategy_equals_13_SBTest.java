package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_equals_13_SBTest {

    @Test
    public void testEquals() {
        // Create a cache strategy with a small max size (the exact value is not important for equality)
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);
        cache.put("alpha", 1);
        cache.put("beta", 2);

        // A regular HashMap with the same entries should be considered equal
        Map<String, Integer> sameEntries = new HashMap<>();
        sameEntries.put("alpha", 1);
        sameEntries.put("beta", 2);
        assertTrue("Cache should be equal to a Map with the same entry set", cache.equals(sameEntries));
        // The reverse direction (Map.equals) also relies on entrySet, so it should be true as well
        assertTrue("Map should be equal to the cache with the same entry set", sameEntries.equals(cache));

        // A Map with different entries must not be equal
        Map<String, Integer> differentEntries = new HashMap<>();
        differentEntries.put("alpha", 1);
        differentEntries.put("gamma", 3);
        assertFalse("Cache must not be equal to a Map with a different entry set", cache.equals(differentEntries));

        // Equality with a non‑Map object must be false
        assertFalse("Cache must not be equal to an object that is not a Map", cache.equals("not a map"));

        // The cache must be equal to itself
        assertTrue("Cache must be equal to itself", cache.equals(cache));
    }
}
