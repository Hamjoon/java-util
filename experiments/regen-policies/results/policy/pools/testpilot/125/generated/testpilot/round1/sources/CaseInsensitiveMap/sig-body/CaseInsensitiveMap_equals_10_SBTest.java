package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class CaseInsensitiveMap_equals_10_SBTest {

    @Test
    public void testEquals() {
        // Create the primary CaseInsensitiveMap and populate it
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("KeyOne", "value1");
        ciMap.put("keyTwo", "value2");

        // 1. Same instance should be equal
        assertTrue("Map should be equal to itself", ciMap.equals(ciMap));

        // 2. Equality with a regular Map that has the same entries but different key cases
        Map<String, String> hashMapSame = new HashMap<>();
        hashMapSame.put("keyone", "value1");   // lower‑case key
        hashMapSame.put("KEYTWO", "value2");   // upper‑case key
        assertTrue("CaseInsensitiveMap should equal a Map with same entries ignoring key case",
                ciMap.equals(hashMapSame));

        // 3. Equality with another CaseInsensitiveMap having same entries in different cases
        CaseInsensitiveMap<String, String> ciMapOther = new CaseInsensitiveMap<>();
        ciMapOther.put("KEYONE", "value1");
        ciMapOther.put("keytwo", "value2");
        assertTrue("CaseInsensitiveMap should equal another CaseInsensitiveMap with same entries ignoring case",
                ciMap.equals(ciMapOther));

        // 4. Different value for an existing key -> not equal
        Map<String, String> hashMapDiffValue = new HashMap<>(hashMapSame);
        hashMapDiffValue.put("keyone", "different");
        assertFalse("Maps with different values for the same key must not be equal",
                ciMap.equals(hashMapDiffValue));

        // 5. Extra entry in the other map -> not equal
        Map<String, String> hashMapExtra = new HashMap<>(hashMapSame);
        hashMapExtra.put("extraKey", "extraValue");
        assertFalse("Maps of different size must not be equal",
                ciMap.equals(hashMapExtra));

        // 6. Non‑Map object -> not equal
        assertFalse("Map should not be equal to an object of a different type",
                ciMap.equals("I am not a map"));
    }
}
