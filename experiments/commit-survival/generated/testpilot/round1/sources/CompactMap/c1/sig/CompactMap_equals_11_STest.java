package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code equals(Object)} implementation of {@link CompactMap}.
 */
public class CompactMap_equals_11_STest {

    @Test
    public void testEquals() {
        // --- Setup two CompactMap instances with identical contents ---
        CompactMap<String, Integer> mapA = new CompactMap<>();
        mapA.put("one", 1);
        mapA.put("two", 2);
        mapA.put("three", 3);

        CompactMap<String, Integer> mapB = new CompactMap<>();
        mapB.put("one", 1);
        mapB.put("two", 2);
        mapB.put("three", 3);

        // Reflexive
        assertTrue("CompactMap should be equal to itself", mapA.equals(mapA));

        // Symmetric & consistent with another CompactMap having the same entries
        assertTrue("Two CompactMaps with identical entries must be equal", mapA.equals(mapB));
        assertTrue("Symmetry: mapB should also be equal to mapA", mapB.equals(mapA));

        // Equality with a standard HashMap (Map contract)
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("one", 1);
        hashMap.put("two", 2);
        hashMap.put("three", 3);
        assertTrue("CompactMap must be equal to any Map with the same entries", mapA.equals(hashMap));

        // --- Different content ---
        CompactMap<String, Integer> mapC = new CompactMap<>();
        mapC.put("one", 1);
        mapC.put("two", 99); // different value
        mapC.put("three", 3);
        assertFalse("CompactMap with a differing value must not be equal", mapA.equals(mapC));

        // --- Null comparison ---
        assertFalse("CompactMap must not be equal to null", mapA.equals(null));

        // --- Different type (non‑Map) ---
        String notAMap = "I am not a map";
        assertFalse("CompactMap must not be equal to an object of a different type", mapA.equals(notAMap));
    }
}
