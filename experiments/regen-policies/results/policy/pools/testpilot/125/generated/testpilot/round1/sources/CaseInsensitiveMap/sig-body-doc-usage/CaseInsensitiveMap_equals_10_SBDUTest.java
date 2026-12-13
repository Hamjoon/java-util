package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CaseInsensitiveMap#equals(Object)}.
 */
public class CaseInsensitiveMap_equals_10_SBDUTest {

    @Test
    public void testEquals() {
        // Create a CaseInsensitiveMap with mixed‑case keys
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("KeyOne", 1);
        ciMap.put("KEYTWO", 2);

        // 1. Equality with another Map that uses different key cases but same values
        Map<String, Integer> otherMapSame = new HashMap<>();
        otherMapSame.put("keyone", 1);
        otherMapSame.put("keytwo", 2);
        assertTrue("Maps with case‑insensitive matching keys should be equal", ciMap.equals(otherMapSame));

        // 2. Equality with itself (reflexive property)
        assertTrue("Map should be equal to itself", ciMap.equals(ciMap));

        // 3. Inequality when a value differs
        Map<String, Integer> otherMapDiffValue = new HashMap<>();
        otherMapDiffValue.put("keyone", 99); // different value
        otherMapDiffValue.put("keytwo", 2);
        assertFalse("Maps with differing values should not be equal", ciMap.equals(otherMapDiffValue));

        // 4. Inequality when the other map has an extra entry
        Map<String, Integer> otherMapExtraKey = new HashMap<>();
        otherMapExtraKey.put("keyone", 1);
        otherMapExtraKey.put("keytwo", 2);
        otherMapExtraKey.put("keythree", 3);
        assertFalse("Maps with different sizes should not be equal", ciMap.equals(otherMapExtraKey));

        // 5. Inequality when the other object is not a Map
        assertFalse("Map should not be equal to a non‑Map object", ciMap.equals("not a map"));
    }
}
