package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class CaseInsensitiveMap_equals_10_SBTest {

    @Test
    public void testEquals() {
        // Create a CaseInsensitiveMap with mixed‑case keys and a null value
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("keyTwo", 2);
        map.put("KEYTHREE", null);

        // 1. Equality with itself
        assertTrue("Map should be equal to itself", map.equals(map));

        // 2. Equality with another CaseInsensitiveMap that uses different key casing
        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();
        map2.put("keyone", 1);
        map2.put("KEYTWO", 2);
        map2.put("keythree", null);
        assertTrue("Maps with same entries but different key case must be equal", map.equals(map2));
        assertTrue("Symmetric equality must hold", map2.equals(map));

        // 3. Equality with a regular HashMap that uses the exact same key strings
        Map<String, Integer> hashSameCase = new HashMap<>();
        hashSameCase.put("KeyOne", 1);
        hashSameCase.put("keyTwo", 2);
        hashSameCase.put("KEYTHREE", null);
        assertTrue("CaseInsensitiveMap should equal a standard Map with identical keys/values", map.equals(hashSameCase));

        // 4. Equality with a regular HashMap that uses different key casing
        // CaseInsensitiveMap treats keys case‑insensitively even when compared to a plain Map,
        // so this should be considered equal.
        Map<String, Integer> hashDiffCase = new HashMap<>();
        hashDiffCase.put("keyone", 1);
        hashDiffCase.put("keytwo", 2);
        hashDiffCase.put("keythree", null);
        assertTrue("CaseInsensitiveMap should consider maps equal even if the other map's keys differ only by case", map.equals(hashDiffCase));

        // 5. Different size -> not equal
        Map<String, Integer> smaller = new HashMap<>();
        smaller.put("KeyOne", 1);
        assertFalse("Maps of different sizes must not be equal", map.equals(smaller));

        // 6. Same size but a missing key -> not equal
        Map<String, Integer> missingKey = new HashMap<>();
        missingKey.put("KeyOne", 1);
        missingKey.put("keyTwo", 2);
        missingKey.put("OtherKey", 3);
        assertFalse("Maps missing a key must not be equal", map.equals(missingKey));

        // 7. Same keys but a different value -> not equal
        Map<String, Integer> diffValue = new HashMap<>();
        diffValue.put("KeyOne", 99);
        diffValue.put("keyTwo", 2);
        diffValue.put("KEYTHREE", null);
        assertFalse("Maps with differing values must not be equal", map.equals(diffValue));

        // 8. Comparison with a non‑Map object -> not equal
        assertFalse("Map should not be equal to an object of a different type", map.equals("not a map"));
    }
}
