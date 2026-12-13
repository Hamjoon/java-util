package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.Map;
import java.util.HashMap;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_equals_10_SUTest {

    @Test
    public void testEquals() {
        // Two CaseInsensitiveMap instances with same logical entries but different key cases
        CaseInsensitiveMap<String, Integer> map1 = new CaseInsensitiveMap<>();
        map1.put("KeyOne", 1);
        map1.put("KeyTwo", 2);

        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();
        map2.put("keyone", 1);   // lower‑case key
        map2.put("KEYTWO", 2);   // upper‑case key

        // Equality should be true regardless of key case
        assertTrue("Maps with same entries differing only by key case must be equal", map1.equals(map2));
        assertTrue("Symmetric equality must hold", map2.equals(map1));

        // Different value for an existing key – should not be equal
        CaseInsensitiveMap<String, Integer> mapDiffValue = new CaseInsensitiveMap<>();
        mapDiffValue.put("keyone", 99);
        mapDiffValue.put("keytwo", 2);
        assertFalse("Maps differing by value must not be equal", map1.equals(mapDiffValue));

        // Different key (no case‑insensitive match) – should not be equal
        CaseInsensitiveMap<String, Integer> mapDiffKey = new CaseInsensitiveMap<>();
        mapDiffKey.put("keythree", 3);
        assertFalse("Maps with non‑matching keys must not be equal", map1.equals(mapDiffKey));

        // Comparison with a regular HashMap – should be true because CaseInsensitiveMap
        // treats any Map with matching entries (ignoring case) as equal.
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("KeyOne", 1);
        hashMap.put("KeyTwo", 2);
        assertTrue("CaseInsensitiveMap should be equal to a plain HashMap with same entries (case‑insensitive)", map1.equals(hashMap));
        assertTrue("Equality must be symmetric with a plain HashMap", hashMap.equals(map1));

        // Comparison with null – must be false
        assertFalse("Map must not be equal to null", map1.equals(null));
    }
}
