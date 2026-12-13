package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_equals_10_SBDUTest {

    @Test
    public void testEquals() {
        // 1. Equality with case‑insensitive keys against a regular Map
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("KeyOne", 1);
        ciMap.put("KEYTWO", 2);
        ciMap.put("keyThree", 3);

        Map<String, Integer> regularMap = new HashMap<>();
        regularMap.put("keyone", 1);   // different case
        regularMap.put("keytwo", 2);
        regularMap.put("KEYTHREE", 3);

        assertTrue("CaseInsensitiveMap should be equal to a Map with same entries ignoring key case",
                ciMap.equals(regularMap));

        // 2. Equality with another CaseInsensitiveMap having same logical entries
        CaseInsensitiveMap<String, Integer> ciMapCopy = new CaseInsensitiveMap<>();
        ciMapCopy.put("KEYONE", 1);
        ciMapCopy.put("keytwo", 2);
        ciMapCopy.put("KeyThree", 3);
        assertTrue("Two CaseInsensitiveMaps with same logical entries must be equal", ciMap.equals(ciMapCopy));

        // 3. Inequality when a value differs
        ciMapCopy.put("keytwo", 99);
        assertFalse("Maps differing by a value must not be equal", ciMap.equals(ciMapCopy));

        // 4. Inequality when sizes differ
        ciMapCopy.remove("keytwo");
        assertFalse("Maps with different sizes must not be equal", ciMap.equals(ciMapCopy));

        // 5. Equality with itself
        assertTrue("Map must be equal to itself", ciMap.equals(ciMap));

        // 6. Inequality with non‑Map object
        assertFalse("Map must not be equal to an unrelated object", ciMap.equals("not a map"));

        // 7. Null values handling – both maps contain a null value for the same key
        ciMap.put("nullKey", null);
        regularMap.put("NULLKEY", null);
        assertTrue("Maps with matching null values should be equal", ciMap.equals(regularMap));

        // 8. Null values mismatch – one map has null, the other has a non‑null value
        regularMap.put("NULLKEY", 0);
        assertFalse("Maps differing by null vs non‑null value must not be equal", ciMap.equals(regularMap));
    }
}
