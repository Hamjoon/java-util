package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsValue_4_SBTest {

    @Test
    public void testContainsValue() {
        // ----- empty map (EMPTY_MAP branch) -----
        CompactMap<String, String> empty = new CompactMap<>();
        assertFalse("Empty map should not contain any value", empty.containsValue("any"));

        // ----- size == 1 (single entry, logical single value branch) -----
        CompactMap<String, String> single = new CompactMap<>();
        single.put("k1", "v1");
        assertTrue("Map with one entry should contain its value", single.containsValue("v1"));
        assertFalse("Map with one entry should not contain a different value", single.containsValue("v2"));

        // ----- compact representation (Object[] branch) -----
        // Two entries are still stored in the compact Object[] form (threshold is >2 and <=8)
        CompactMap<String, String> compact = new CompactMap<>();
        compact.put("a", "alpha");
        compact.put("b", "beta");
        assertTrue("Compact map should contain an existing value", compact.containsValue("beta"));
        assertFalse("Compact map should not contain a non‑existing value", compact.containsValue("gamma"));

        // ----- map representation (Map branch) -----
        // Adding more than the compact threshold forces conversion to a regular Map.
        CompactMap<Integer, Integer> large = new CompactMap<>();
        for (int i = 0; i < 10; i++) {          // 10 > typical compact threshold (8)
            large.put(i, i * 10);
        }
        assertTrue("Large map should contain a value present in the underlying map", large.containsValue(90));
        assertFalse("Large map should not contain a value that is not present", large.containsValue(999));
    }
}
