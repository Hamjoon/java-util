package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CaseInsensitiveMap#equals(Object)}.
 */
public class CaseInsensitiveMap_equals_10_STest {

    @Test
    public void testEquals() {
        // Create a CaseInsensitiveMap and populate it.
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("Key", "value");

        // Reflexive: map should equal itself.
        assertTrue(ciMap.equals(ciMap));

        // Symmetric with another CaseInsensitiveMap using a different key case.
        CaseInsensitiveMap<String, String> ciMap2 = new CaseInsensitiveMap<>();
        ciMap2.put("key", "value");
        assertTrue(ciMap.equals(ciMap2));
        assertTrue(ciMap2.equals(ciMap));

        // Equality with a regular HashMap that has the same entry (different key case).
        Map<String, String> hashMap = new HashMap<>();
        hashMap.put("KEY", "value");
        assertTrue(ciMap.equals(hashMap));
        // The reverse direction should also be true because CaseInsensitiveMap's equals
        // implementation is expected to handle any Map.
        assertTrue(hashMap.equals(ciMap));

        // Different value for the same (case‑insensitive) key should make equals return false.
        CaseInsensitiveMap<String, String> ciMap3 = new CaseInsensitiveMap<>();
        ciMap3.put("key", "different");
        assertFalse(ciMap.equals(ciMap3));

        // Comparing with null must return false.
        assertFalse(ciMap.equals(null));

        // Comparing with an object of an unrelated type must return false.
        assertFalse(ciMap.equals("some string"));
    }
}
