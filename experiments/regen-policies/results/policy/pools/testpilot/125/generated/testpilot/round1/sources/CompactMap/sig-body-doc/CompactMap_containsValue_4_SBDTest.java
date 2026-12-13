package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsValue_4_SBDTest {

    @Test
    public void testContainsValue() {
        // ----- empty map -------------------------------------------------------
        CompactMap<String, String> empty = new CompactMap<>();
        assertFalse("Empty map should not contain any value", empty.containsValue("anything"));
        assertFalse("Empty map should not contain null value", empty.containsValue(null));

        // ----- single entry (size == 1) ----------------------------------------
        CompactMap<String, String> single = new CompactMap<>();
        single.put("k1", "v1");
        assertTrue("Map should contain the inserted value", single.containsValue("v1"));
        assertFalse("Map should not contain a non‑existent value", single.containsValue("v2"));

        // also test null values
        single.put("k2", null);
        assertTrue("Map should report presence of null value", single.containsValue(null));
        assertFalse("Map should not report a non‑existent non‑null value", single.containsValue("v2"));

        // ----- small map (internal Object[] representation) --------------------
        CompactMap<Integer, Integer> small = new CompactMap<>();
        small.put(1, 10);
        small.put(2, 20);
        small.put(3, 30);
        assertTrue("Small map should contain an existing value", small.containsValue(20));
        assertFalse("Small map should not contain a missing value", small.containsValue(40));

        // ----- large map (internal Map representation) -------------------------
        CompactMap<Integer, String> large = new CompactMap<>();
        for (int i = 0; i < 20; i++) {
            large.put(i, "val" + i);
        }
        assertTrue("Large map should contain an existing value", large.containsValue("val15"));
        assertFalse("Large map should not contain a missing value", large.containsValue("missing"));
    }
}
