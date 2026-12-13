package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class CaseInsensitiveMap_equals_10_SUTest {

    @Test
    public void testEquals() {
        // Create two CaseInsensitiveMap instances with the same logical entries but different key cases
        CaseInsensitiveMap<String, Integer> map1 = new CaseInsensitiveMap<>();
        map1.put("KeyOne", 100);
        map1.put("KeyTwo", 200);

        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();
        map2.put("keyone", 100);   // different case
        map2.put("KEYTWO", 200);   // different case

        // They should be equal (case‑insensitive key handling)
        assertTrue("Maps with same entries but different key case must be equal", map1.equals(map2));
        assertTrue("Equality must be symmetric", map2.equals(map1));

        // Change a value in map2 – now they should not be equal
        map2.put("keyone", 999);
        assertFalse("Maps with different values must not be equal", map1.equals(map2));

        // Equality with null must be false
        assertFalse("Map must not be equal to null", map1.equals(null));

        // Equality with an object of a different type must be false
        assertFalse("Map must not be equal to an unrelated object", map1.equals("some string"));

        // Equality with a regular HashMap that has the same entries (case‑sensitive) should be true
        // because CaseInsensitiveMap's equals treats any Map with matching entries as equal,
        // ignoring case differences in keys.
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("KeyOne", 100);
        hashMap.put("KeyTwo", 200);
        assertTrue("CaseInsensitiveMap should be equal to a plain HashMap with same entries", map1.equals(hashMap));
    }
}
