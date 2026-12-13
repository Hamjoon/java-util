package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_get_6_SBUTest {

    @Test
    public void testGet() {
        // Create a case‑insensitive map and populate it with mixed‑case keys
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "Value1");
        map.put("KEYTWO", "Value2");
        map.put("keyThree", "Value3");

        // Verify that look‑ups are case‑insensitive
        assertEquals("Value1", map.get("keyone"));
        assertEquals("Value1", map.get("KEYONE"));
        assertEquals("Value2", map.get("keytwo"));
        assertEquals("Value2", map.get("KeYtWo"));
        assertEquals("Value3", map.get("KEYTHREE"));
        assertEquals("Value3", map.get("keyThree")); // same case works as well

        // Unknown key should return null
        assertNull(map.get("nonexistent"));

        // Null key should safely return null (no NPE)
        assertNull(map.get(null));

        // Non‑String keys are not converted; they must match exactly
        map.put("123", "numericString");
        assertNull(map.get(123));                 // integer key does not match the string key
        assertEquals("numericString", map.get("123"));
        assertEquals("numericString", map.get("123".toUpperCase()));
    }
}
