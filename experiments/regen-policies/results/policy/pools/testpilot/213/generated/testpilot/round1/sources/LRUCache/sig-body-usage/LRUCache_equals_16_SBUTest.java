package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code equals(Object)} implementation of {@link LRUCache}.
 * The method delegates to the underlying cache strategy, which ultimately
 * compares the cache contents with another {@link Map}.  This test verifies
 * the contract for:
 * <ul>
 *   <li>reflexivity (cache equals itself)</li>
 *   <li>equality with another map that has the same entries</li>
 *   <li>inequality with a non‑map object</li>
 *   <li>inequality with a map that has different contents</li>
 *   <li>inequality with {@code null}</li>
 * </ul>
 */
public class LRUCache_equals_16_SBUTest {

    @Test
    public void testEquals() {
        // Create a cache and populate it
        LRUCache<Integer, String> cache = new LRUCache<>(5);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // 1. Reflexivity – a cache must be equal to itself
        assertTrue("Cache should be equal to itself", cache.equals(cache));

        // 2. Equality with another Map that has the same entries
        Map<Integer, String> sameEntries = new HashMap<>();
        sameEntries.put(1, "one");
        sameEntries.put(2, "two");
        sameEntries.put(3, "three");
        assertTrue("Cache should be equal to a Map with identical entries", cache.equals(sameEntries));

        // 3. Inequality with a non‑Map object
        String notAMap = "I am not a map";
        assertFalse("Cache should not be equal to a non‑Map object", cache.equals(notAMap));

        // 4. Inequality with a Map that has different contents
        Map<Integer, String> differentEntries = new HashMap<>();
        differentEntries.put(1, "one");
        differentEntries.put(2, "two");
        // note: missing key 3 and a different value for key 2
        differentEntries.put(2, "TWO");
        assertFalse("Cache should not be equal to a Map with different entries", cache.equals(differentEntries));

        // 5. Inequality with null
        assertFalse("Cache should not be equal to null", cache.equals(null));
    }
}
