package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.HashMap;
import java.util.HashSet;
import java.util.AbstractMap;
import org.mockito.Mockito;

public class LockingLRUCacheStrategy_equals_13_SBUTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testEquals() {
        // Create a mock that calls real methods (so equals() runs its actual code)
        LockingLRUCacheStrategy<String, String> cache =
                Mockito.mock(LockingLRUCacheStrategy.class, Mockito.CALLS_REAL_METHODS);

        // Prepare a concrete entry set that the mock will return
        Set<Map.Entry<String, String>> entrySet = new HashSet<>();
        entrySet.add(new AbstractMap.SimpleEntry<>("key1", "value1"));
        entrySet.add(new AbstractMap.SimpleEntry<>("key2", "value2"));

        // Stub entrySet() to return the prepared set
        Mockito.when(cache.entrySet()).thenReturn(entrySet);

        // 1. Equality with another Map that has the same entries
        Map<String, String> sameMap = new HashMap<>();
        sameMap.put("key1", "value1");
        sameMap.put("key2", "value2");
        assertTrue("Cache should be equal to a Map with identical entries", cache.equals(sameMap));

        // 2. Inequality with a Map that differs
        Map<String, String> differentMap = new HashMap<>();
        differentMap.put("key1", "value1"); // missing key2
        assertFalse("Cache should not be equal to a Map with different entries", cache.equals(differentMap));

        // 3. Inequality when compared to a non‑Map object
        assertFalse("Cache should not be equal to an object that is not a Map", cache.equals("not a map"));

        // 4. Reflexivity – the cache must be equal to itself
        assertTrue("Cache should be equal to itself (reflexive property)", cache.equals(cache));
    }
}
