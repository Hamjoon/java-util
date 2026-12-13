package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CaseInsensitiveMap#equals(Object)}.
 */
public class CaseInsensitiveMap_equals_10_SBUTest {

    @Test
    public void testEquals() {
        // ----- 1. Equality with itself (trivial true) -----
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);
        assertTrue("Map should be equal to itself", map.equals(map));

        // ----- 2. Equality with another Map having the same entry but different key case -----
        Map<String, Integer> otherCaseMap = new HashMap<>();
        otherCaseMap.put("key", 1);               // lower‑case key
        assertTrue("CaseInsensitiveMap must treat keys case‑insensitively",
                map.equals(otherCaseMap));

        // ----- 3. Inequality when the other map has a different value for the same key -----
        otherCaseMap.put("key", 2);               // change value
        assertFalse("Maps with different values for the same key must not be equal",
                map.equals(otherCaseMap));

        // ----- 4. Inequality when the other map is missing a key -----
        otherCaseMap.clear();
        otherCaseMap.put("other", 1);
        assertFalse("Maps with different key sets must not be equal",
                map.equals(otherCaseMap));

        // ----- 5. Inequality when the other object is not a Map -----
        assertFalse("Map should not be equal to a non‑Map object",
                map.equals("not a map"));

        // ----- 6. Inequality when the other map has a different size -----
        otherCaseMap.clear();
        otherCaseMap.put("key", 1);
        otherCaseMap.put("another", 2);          // extra entry makes size differ
        assertFalse("Maps with different sizes must not be equal",
                map.equals(otherCaseMap));
    }
}
