package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#containsKey(Object)} covering the different internal
 * representations (empty, single entry, array‑backed, and delegate {@link Map}).
 */
public class CompactMap_containsKey_4_SBDTest {

    @Test
    public void testContainsKey() throws Exception {
        // 1. Empty map – should return false for any key
        CompactMap<String, Integer> emptyMap = new CompactMap<>();
        assertFalse("Empty map must not contain any key", emptyMap.containsKey("any"));

        // 2. Single entry – internal representation is a single key/value pair
        CompactMap<String, Integer> singleMap = new CompactMap<>();
        singleMap.put("one", 1);
        assertTrue("Map should contain the key that was added", singleMap.containsKey("one"));
        assertFalse("Map should not contain a key that was never added", singleMap.containsKey("two"));

        // 3. Small map (array‑backed) – still below the compact size threshold
        CompactMap<String, Integer> arrayMap = new CompactMap<>();
        arrayMap.put("a", 10);
        arrayMap.put("b", 20);
        arrayMap.put("c", 30);
        assertTrue(arrayMap.containsKey("b"));
        assertFalse(arrayMap.containsKey("z"));

        // 4. Large map – triggers delegation to an internal java.util.Map
        CompactMap<String, Integer> largeMap = new CompactMap<>();
        int threshold = 20; // a safe number to exceed the typical compactSize (default is 8)
        for (int i = 0; i < threshold; i++) {
            largeMap.put("key" + i, i);
        }
        // Verify that a known key is present and an unknown key is absent
        assertTrue("Large map must contain a key that was added", largeMap.containsKey("key15"));
        assertFalse("Large map must not contain a key that was never added", largeMap.containsKey("missing"));

        // 5. Verify that the internal delegate is indeed a Map after crossing the threshold
        // (this is not part of the public contract but helps ensure the branch was taken)
        Map<String, Integer> internal = (Map<String, Integer>) largeMap.getClass()
                .getDeclaredField("val")
                .get(largeMap);
        assertTrue("Internal representation should be a Map after exceeding compact size", internal instanceof HashMap);
    }
}
