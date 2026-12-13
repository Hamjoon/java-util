package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class CompactMap_equals_12_SBTest {

    @Test
    public void testEquals() {
        // ----- empty maps ----------------------------------------------------
        CompactMap<String, Integer> emptyCompact = new CompactMap<>();
        Map<String, Integer> emptyHash = new HashMap<>();
        assertTrue(emptyCompact.equals(emptyHash));                 // empty vs empty HashMap
        assertTrue(emptyCompact.equals(new CompactMap<>()));        // empty vs empty CompactMap
        assertTrue(emptyCompact.equals(emptyCompact));              // reflexive
        assertFalse(emptyCompact.equals(null));                     // null check
        assertFalse(emptyCompact.equals("not a map"));              // non‑Map object

        // ----- size‑1 map (fallback path) ------------------------------------
        CompactMap<String, Integer> oneCompact = new CompactMap<>();
        oneCompact.put("a", 1);
        Map<String, Integer> oneHash = new HashMap<>();
        oneHash.put("a", 1);
        assertTrue(oneCompact.equals(oneHash));                     // same single entry

        Map<String, Integer> diffValue = new HashMap<>();
        diffValue.put("a", 2);
        assertFalse(oneCompact.equals(diffValue));                 // same key, different value

        Map<String, Integer> diffKey = new HashMap<>();
        diffKey.put("b", 1);
        assertFalse(oneCompact.equals(diffKey));                    // different key

        // ----- size‑2 map (compact representation, val is Object[]) ----------
        CompactMap<String, Integer> twoCompact = new CompactMap<>();
        twoCompact.put("x", 10);
        twoCompact.put("y", null);          // include a null value
        Map<String, Integer> twoHash = new HashMap<>();
        twoHash.put("x", 10);
        twoHash.put("y", null);
        assertTrue(twoCompact.equals(twoHash));                     // identical content

        twoHash.put("y", 5);                // change the null entry to a non‑null
        assertFalse(twoCompact.equals(twoHash));                    // now they differ

        // ----- larger map (internal Map representation, val instanceof Map) --
        CompactMap<String, Integer> bigCompact = new CompactMap<>();
        Map<String, Integer> bigHash = new HashMap<>();
        for (int i = 0; i < 12; i++) {        // exceed typical compactSize
            String key = "k" + i;
            Integer val = i;
            bigCompact.put(key, val);
            bigHash.put(key, val);
        }
        assertTrue(bigCompact.equals(bigHash));                     // same large map

        bigHash.remove("k5");               // remove one entry
        assertFalse(bigCompact.equals(bigHash));                    // now unequal

        // ----- equality with another CompactMap of the same size > compactSize --
        CompactMap<String, Integer> anotherBig = new CompactMap<>();
        for (int i = 0; i < 12; i++) {
            anotherBig.put("k" + i, i);
        }
        assertTrue(bigCompact.equals(anotherBig));                  // both CompactMaps, same content
    }
}
