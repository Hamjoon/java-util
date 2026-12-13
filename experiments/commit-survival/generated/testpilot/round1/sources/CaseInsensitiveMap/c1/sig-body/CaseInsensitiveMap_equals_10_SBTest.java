package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class CaseInsensitiveMap_equals_10_SBTest {

    @Test
    public void testEquals() {
        // Reflexive equality
        CaseInsensitiveMap<String, Integer> map1 = new CaseInsensitiveMap<>();
        map1.put("Key", 1);
        map1.put("Another", 2);
        assertTrue("Map should be equal to itself", map1.equals(map1));

        // Equality with another CaseInsensitiveMap using different key cases
        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();
        map2.put("key", 1);
        map2.put("another", 2);
        assertTrue("Maps with same entries ignoring case should be equal", map1.equals(map2));
        assertTrue("Symmetric equality should hold", map2.equals(map1));

        // Equality with a regular HashMap (keys differ only by case)
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("KEY", 1);
        hashMap.put("ANOTHER", 2);
        assertTrue("CaseInsensitiveMap should equal a regular Map with case‑insensitive matching keys", map1.equals(hashMap));

        // Inequality when a value differs
        CaseInsensitiveMap<String, Integer> mapDiffValue = new CaseInsensitiveMap<>();
        mapDiffValue.put("key", 1);
        mapDiffValue.put("another", 3); // different value
        assertFalse("Maps with differing values must not be equal", map1.equals(mapDiffValue));

        // Inequality when sizes differ
        CaseInsensitiveMap<String, Integer> mapSmaller = new CaseInsensitiveMap<>();
        mapSmaller.put("key", 1);
        assertFalse("Maps of different sizes must not be equal", map1.equals(mapSmaller));

        // Inequality with a non‑Map object
        Object notAMap = "I am not a map";
        assertFalse("Map should not be equal to a non‑Map object", map1.equals(notAMap));

        // Inequality with null
        assertFalse("Map should not be equal to null", map1.equals(null));
    }
}
