package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CaseInsensitiveMap#equals(Object)}.
 */
public class CaseInsensitiveMap_equals_10_SBTest {

    @Test
    public void testEquals() {
        // 1. Same instance should be equal
        CaseInsensitiveMap<String, Integer> map1 = new CaseInsensitiveMap<>();
        map1.put("Key", 1);
        map1.put("Another", 2);
        assertTrue("Map should be equal to itself", map1.equals(map1));

        // 2. Different case keys – should be equal
        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();
        map2.put("key", 1);          // lower‑case key
        map2.put("another", 2);      // lower‑case key
        assertTrue("Maps with case‑insensitive keys should be equal", map1.equals(map2));
        assertTrue("Equality should be symmetric", map2.equals(map1));

        // 3. Equality with a regular HashMap having the same entries (case‑insensitive lookup)
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("key", 1);
        hashMap.put("another", 2);
        assertTrue("CaseInsensitiveMap should equal a regular Map with matching entries", map1.equals(hashMap));
        // Note: hashMap.equals(map1) is false because HashMap is case‑sensitive; we only test the
        // direction defined by CaseInsensitiveMap#equals.

        // 4. Different values for the same keys – should not be equal
        CaseInsensitiveMap<String, Integer> mapDiffValue = new CaseInsensitiveMap<>();
        mapDiffValue.put("Key", 99);
        mapDiffValue.put("Another", 2);
        assertFalse("Maps with different values should not be equal", map1.equals(mapDiffValue));

        // 5. Extra entry in the other map – should not be equal
        CaseInsensitiveMap<String, Integer> mapExtra = new CaseInsensitiveMap<>(map1);
        mapExtra.put("extra", 3);
        assertFalse("Maps with different sizes should not be equal", map1.equals(mapExtra));

        // 6. Other object not a Map – should not be equal
        assertFalse("Map should not be equal to a non‑Map object", map1.equals("not a map"));

        // 7. Null values handling – should be equal when both have null for the same (case‑insensitive) key
        CaseInsensitiveMap<String, String> mapNull1 = new CaseInsensitiveMap<>();
        mapNull1.put("nullKey", null);
        CaseInsensitiveMap<String, String> mapNull2 = new CaseInsensitiveMap<>();
        mapNull2.put("NULLKEY", null);
        assertTrue("Maps with null values for case‑insensitive matching keys should be equal", mapNull1.equals(mapNull2));
    }
}
