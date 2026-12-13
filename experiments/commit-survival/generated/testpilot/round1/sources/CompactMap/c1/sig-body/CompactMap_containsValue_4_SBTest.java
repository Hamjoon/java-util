package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsValue_4_SBTest {

    @Test
    public void testContainsValue() {
        // ----- empty map (EMPTY_MAP branch) -----
        CompactMap<String, Integer> emptyMap = new CompactMap<>();
        assertFalse("Empty map should not contain any value", emptyMap.containsValue(1));

        // ----- single entry map (size == 1 branch) -----
        CompactMap<String, Integer> singleMap = new CompactMap<>();
        singleMap.put("one", 1);
        assertTrue("Map with a single entry should contain its value", singleMap.containsValue(1));
        assertFalse("Map with a single entry should not contain a different value", singleMap.containsValue(2));

        // ----- compact size map (Object[] branch) -----
        CompactMap<String, Integer> compactMap = new CompactMap<>();
        compactMap.put("a", 10);
        compactMap.put("b", 20);   // still within the compact threshold
        assertTrue("Compact map should contain a value present in the Object[] storage", compactMap.containsValue(20));
        assertFalse("Compact map should not contain a value that is not present", compactMap.containsValue(30));

        // ----- large map (Map branch) -----
        CompactMap<String, Integer> largeMap = new CompactMap<>();
        // Insert enough entries to force the internal representation to switch to a regular Map.
        // The exact compact threshold is implementation‑specific; 20 entries is safely above it.
        for (int i = 0; i < 20; i++) {
            largeMap.put("key" + i, i);
        }
        assertTrue("Large map should contain a value that was added", largeMap.containsValue(15));
        assertFalse("Large map should not contain a value that was never added", largeMap.containsValue(100));
    }
}
