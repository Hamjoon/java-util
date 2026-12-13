package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class CompactMap_equals_12_SBDTest {

    @Test
    public void testEquals() {
        // Reflexive – same instance
        CompactMap<String, Integer> map1 = new CompactMap<>();
        map1.put("a", 1);
        assertTrue("Map should be equal to itself", map1.equals(map1));

        // Symmetric – another CompactMap with identical contents
        CompactMap<String, Integer> map2 = new CompactMap<>();
        map2.put("a", 1);
        assertTrue("Two CompactMaps with same entries must be equal", map1.equals(map2));
        assertTrue("Equality must be symmetric", map2.equals(map1));

        // Equality with a standard HashMap having the same entries
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("a", 1);
        assertTrue("CompactMap must equal a HashMap with identical entries", map1.equals(hashMap));
        assertTrue("HashMap must equal a CompactMap with identical entries", hashMap.equals(map1));

        // Different size – should not be equal
        CompactMap<String, Integer> map3 = new CompactMap<>();
        map3.put("a", 1);
        map3.put("b", 2);
        assertFalse("Maps of different sizes must not be equal", map1.equals(map3));

        // Same size, different value – should not be equal
        CompactMap<String, Integer> map4 = new CompactMap<>();
        map4.put("a", 2);
        assertFalse("Maps with same keys but different values must not be equal", map1.equals(map4));

        // Null values – both maps contain the same null mapping
        CompactMap<String, String> nullMap1 = new CompactMap<>();
        nullMap1.put("k", null);
        CompactMap<String, String> nullMap2 = new CompactMap<>();
        nullMap2.put("k", null);
        assertTrue("Maps with identical null values must be equal", nullMap1.equals(nullMap2));

        // Empty maps – both CompactMap and HashMap
        CompactMap<String, String> emptyCompact = new CompactMap<>();
        CompactMap<String, String> anotherEmptyCompact = new CompactMap<>();
        assertTrue("Two empty CompactMaps must be equal", emptyCompact.equals(anotherEmptyCompact));
        assertTrue("Empty CompactMap must equal an empty HashMap", emptyCompact.equals(new HashMap<>()));

        // Non‑Map object – should return false
        assertFalse("CompactMap must not be equal to a non‑Map object", map1.equals("not a map"));
    }
}
