package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code equals(Object)} implementation of {@link LRUCache}.
 * The test verifies:
 * <ul>
 *   <li>Equality with another LRUCache containing the same entries.</li>
 *   <li>Inequality when the other cache has different entries.</li>
 *   <li>Equality when compared to a plain {@link Map} with identical contents.</li>
 *   <li>Proper handling of non‑Map objects (should return {@code false}).</li>
 *   <li>Reflexivity (a cache equals itself).</li>
 * </ul>
 */
public class LRUCache_equals_15_SBUTest {

    @Test
    public void testEquals() {
        // Create two LRUCache instances with identical contents
        LRUCache<String, Integer> cacheA = new LRUCache<>(5);
        cacheA.put("one", 1);
        cacheA.put("two", 2);
        cacheA.put("three", 3);

        LRUCache<String, Integer> cacheB = new LRUCache<>(5);
        cacheB.put("one", 1);
        cacheB.put("two", 2);
        cacheB.put("three", 3);

        // Reflexivity
        assertTrue("Cache should be equal to itself", cacheA.equals(cacheA));

        // Equality with another LRUCache having the same entries
        assertTrue("Caches with identical entries should be equal", cacheA.equals(cacheB));
        assertTrue("Equality should be symmetric", cacheB.equals(cacheA));

        // Inequality when the other cache has a different entry
        LRUCache<String, Integer> cacheC = new LRUCache<>(5);
        cacheC.put("one", 1);
        cacheC.put("two", 2);
        cacheC.put("three", 99); // different value
        assertFalse("Caches with differing values should not be equal", cacheA.equals(cacheC));

        // Inequality when the other cache has an extra entry
        LRUCache<String, Integer> cacheD = new LRUCache<>(5);
        cacheD.putAll(cacheA);
        cacheD.put("four", 4);
        assertFalse("Caches with differing sizes should not be equal", cacheA.equals(cacheD));

        // Equality when compared to a plain Map with the same contents
        Map<String, Integer> plainMap = new HashMap<>();
        plainMap.put("one", 1);
        plainMap.put("two", 2);
        plainMap.put("three", 3);
        assertTrue("LRUCache should be equal to a Map with identical entries", cacheA.equals(plainMap));

        // Non‑Map object should return false (covers null as well)
        assertFalse("LRUCache should not be equal to a non‑Map object", cacheA.equals("not a map"));
        assertFalse("LRUCache should not be equal to null", cacheA.equals(null));
    }
}
