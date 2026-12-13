package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class CaseInsensitiveMap_equals_10_SBDTest {

    @Test
    public void testEquals() {
        // Create a CaseInsensitiveMap with mixed‑case keys
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("KeyOne", 1);
        ciMap.put("KEYTWO", 2);

        // Equality with another CaseInsensitiveMap having keys in different case
        CaseInsensitiveMap<String, Integer> ciMap2 = new CaseInsensitiveMap<>();
        ciMap2.put("keyone", 1);
        ciMap2.put("keytwo", 2);
        assertTrue("CaseInsensitiveMap should be equal to another with same entries ignoring key case",
                ciMap.equals(ciMap2));

        // Equality with a regular HashMap having keys in different case
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("KEYONE", 1);
        hashMap.put("keytwo", 2);
        assertTrue("CaseInsensitiveMap should be equal to a Map with same entries ignoring key case",
                ciMap.equals(hashMap));

        // Inequality when a value differs
        Map<String, Integer> diffValueMap = new HashMap<>();
        diffValueMap.put("keyone", 99);
        diffValueMap.put("keytwo", 2);
        assertFalse("Maps with different values must not be equal",
                ciMap.equals(diffValueMap));

        // Inequality when an extra key is present
        Map<String, Integer> extraKeyMap = new HashMap<>();
        extraKeyMap.put("keyone", 1);
        extraKeyMap.put("keytwo", 2);
        extraKeyMap.put("keythree", 3);
        assertFalse("Maps with different sizes must not be equal",
                ciMap.equals(extraKeyMap));

        // Inequality with a non‑Map object
        Object notAMap = "I am not a map";
        assertFalse("Equality should return false for non‑Map objects",
                ciMap.equals(notAMap));

        // Equality with itself
        assertTrue("A map must be equal to itself",
                ciMap.equals(ciMap));

        // Inequality with null
        assertFalse("A map must not be equal to null",
                ciMap.equals(null));
    }
}
