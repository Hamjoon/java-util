package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class CompactMap_equals_12_SDUTest {

    @Test
    public void testEquals() {
        // 1. Equality with another CompactMap having same entries (same insertion order)
        CompactMap<String, Integer> map1 = new CompactMap<>();
        map1.put("a", 1);
        map1.put("b", 2);

        CompactMap<String, Integer> map2 = new CompactMap<>();
        map2.put("a", 1);
        map2.put("b", 2);

        assertTrue("Maps with identical entries should be equal", map1.equals(map2));
        assertTrue("Equality should be symmetric", map2.equals(map1));

        // 2. Equality with another CompactMap having same entries but different insertion order
        CompactMap<String, Integer> map3 = new CompactMap<>();
        map3.put("b", 2);
        map3.put("a", 1);

        assertTrue("Insertion order must not affect equality", map1.equals(map3));

        // 3. Equality with a standard HashMap having the same entries
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("a", 1);
        hashMap.put("b", 2);

        assertTrue("CompactMap should be equal to any Map with the same entries", map1.equals(hashMap));
        assertTrue("Map should be equal to CompactMap with the same entries", hashMap.equals(map1));

        // 4. Inequality when values differ
        CompactMap<String, Integer> mapDiffValue = new CompactMap<>();
        mapDiffValue.put("a", 1);
        mapDiffValue.put("b", 3); // different value

        assertFalse("Maps with different values must not be equal", map1.equals(mapDiffValue));

        // 5. Inequality when a key is missing
        CompactMap<String, Integer> mapMissingKey = new CompactMap<>();
        mapMissingKey.put("a", 1); // missing "b"

        assertFalse("Maps with missing keys must not be equal", map1.equals(mapMissingKey));

        // 6. Equality with null keys and values
        CompactMap<String, String> mapWithNulls1 = new CompactMap<>();
        mapWithNulls1.put(null, null);
        mapWithNulls1.put("key", null);
        mapWithNulls1.put(null, "value"); // overwrites previous null key entry

        CompactMap<String, String> mapWithNulls2 = new CompactMap<>();
        mapWithNulls2.put(null, "value");
        mapWithNulls2.put("key", null);

        assertTrue("Maps containing null keys/values should compare correctly", mapWithNulls1.equals(mapWithNulls2));

        // 7. Comparison with null
        assertFalse("Map should not be equal to null", map1.equals(null));

        // 8. Comparison with a non‑Map object
        assertFalse("Map should not be equal to an object of a different type", map1.equals("not a map"));

        // 9. Reflexivity
        assertTrue("Map must be equal to itself", map1.equals(map1));
    }
}
