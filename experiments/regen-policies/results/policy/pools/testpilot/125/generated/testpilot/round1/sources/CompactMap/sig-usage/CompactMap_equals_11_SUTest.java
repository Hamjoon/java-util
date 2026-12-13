package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#equals(Object)}.
 */
public class CompactMap_equals_11_SUTest {

    @Test
    public void testEquals() {
        // --- Setup two CompactMaps with identical content ---
        CompactMap<String, Integer> map1 = new CompactMap<>();
        map1.put("a", 1);
        map1.put("b", 2);
        map1.put("c", null); // include a null value

        CompactMap<String, Integer> map2 = new CompactMap<>();
        map2.put("b", 2);
        map2.put("c", null);
        map2.put("a", 1); // different insertion order

        // Reflexive
        assertTrue("CompactMap must be equal to itself", map1.equals(map1));

        // Symmetric & content equality
        assertTrue("Two CompactMaps with same entries must be equal (map1 vs map2)", map1.equals(map2));
        assertTrue("Two CompactMaps with same entries must be equal (map2 vs map1)", map2.equals(map1));

        // Equality with a standard HashMap having the same entries
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("c", null);
        hashMap.put("a", 1);
        hashMap.put("b", 2);
        assertTrue("CompactMap must be equal to a regular Map with identical entries", map1.equals(hashMap));
        assertTrue("Regular Map must be equal to CompactMap with identical entries", hashMap.equals(map1));

        // Different content (value change)
        CompactMap<String, Integer> mapDiffValue = new CompactMap<>();
        mapDiffValue.put("a", 1);
        mapDiffValue.put("b", 3); // different value
        mapDiffValue.put("c", null);
        assertFalse("Maps with differing values must not be equal", map1.equals(mapDiffValue));

        // Different content (missing key)
        CompactMap<String, Integer> mapMissingKey = new CompactMap<>();
        mapMissingKey.put("a", 1);
        mapMissingKey.put("b", 2);
        assertFalse("Maps with missing keys must not be equal", map1.equals(mapMissingKey));

        // Null comparison
        assertFalse("Map must not be equal to null", map1.equals(null));

        // Different type comparison
        assertFalse("Map must not be equal to an object of a different type", map1.equals("not a map"));
    }
}
