package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsValue_5_SBDTest {

    @Test
    public void testContainsValue() {
        // ----- empty map -----
        CompactMap<String, String> empty = new CompactMap<>();
        assertFalse("Empty map should not contain any value", empty.containsValue("anything"));
        assertFalse("Empty map should not contain null value", empty.containsValue(null));

        // ----- single entry map -----
        CompactMap<String, String> single = new CompactMap<>();
        single.put("k1", "v1");
        assertTrue("Single‑entry map must contain its value", single.containsValue("v1"));
        assertFalse("Single‑entry map must not contain a different value", single.containsValue("v2"));
        // null value handling
        single.put("k2", null);
        assertTrue("Map must report presence of a null value", single.containsValue(null));

        // ----- array representation (2‑3 entries, still compact) -----
        CompactMap<String, String> arrayMap = new CompactMap<>();
        arrayMap.put("a", "alpha");
        arrayMap.put("b", "beta");
        assertTrue("Array‑backed map must contain an existing value", arrayMap.containsValue("beta"));
        assertFalse("Array‑backed map must not contain a non‑existent value", arrayMap.containsValue("gamma"));

        // ----- map representation (exceeds compact size, switches to HashMap) -----
        CompactMap<Integer, Integer> bigMap = new CompactMap<>();
        // CompactMap switches to a regular Map after a small threshold (commonly 8). Use 9 entries to be safe.
        for (int i = 0; i < 9; i++) {
            bigMap.put(i, i * 10);
        }
        assertTrue("Large map must contain a value that was put in", bigMap.containsValue(30)); // 3 * 10
        assertFalse("Large map must not contain a value that was never added", bigMap.containsValue(999));
    }
}
