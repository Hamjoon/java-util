package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_get_6_SUTest {

    @Test
    public void testGet() {
        // Arrange: create a map and populate it with mixed‑case keys
        CaseInsensitiveMap<String, Object> map = new CaseInsensitiveMap<>();
        map.put("Key", "Value");
        map.put("Number", 42);
        map.put("MixedCase", "Success");

        // Act & Assert: verify that look‑ups are case‑insensitive
        assertEquals("Value", map.get("key"));
        assertEquals("Value", map.get("KEY"));
        assertEquals("Value", map.get("KeY"));

        assertEquals(42, map.get("number"));
        assertEquals(42, map.get("NUMBER"));
        assertEquals(42, map.get("NuMbEr"));

        assertEquals("Success", map.get("mixedcase"));
        assertEquals("Success", map.get("MIXEDCASE"));
        assertEquals("Success", map.get("MiXeDcAsE"));

        // Act & Assert: a missing key should return null (no exception)
        assertNull(map.get("nonexistent"));
    }
}
