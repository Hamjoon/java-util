package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_get_6_SBDUTest {

    @Test
    public void testGet() {
        // Create a map and add entries with mixed‑case keys
        CaseInsensitiveMap<String, Object> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "ValueOne");
        map.put("KEYTWO", 42);
        map.put("kEyThReE", new int[]{1, 2, 3});

        // Retrieval with different capitalisations should succeed
        assertEquals("ValueOne", map.get("keyone"));
        assertEquals("ValueOne", map.get("KEYONE"));
        assertEquals("ValueOne", map.get("KeYOnE"));

        assertEquals(42, map.get("keytwo"));
        assertEquals(42, map.get("KEYTWO"));
        assertEquals(42, map.get("KeYtWo"));

        assertArrayEquals(new int[]{1, 2, 3}, (int[]) map.get("keythree"));
        assertArrayEquals(new int[]{1, 2, 3}, (int[]) map.get("KEYTHREE"));
        assertArrayEquals(new int[]{1, 2, 3}, (int[]) map.get("KeYtHrEe"));

        // Missing key returns null
        assertNull(map.get("nonexistent"));
        assertNull(map.get("KEYFOUR"));

        // Null key should also return null (no NPE)
        assertNull(map.get(null));

        // Non‑String keys are stored and retrieved unchanged
        map.put(123, "numericKey");
        assertEquals("numericKey", map.get(123));
        // A String that looks like the numeric key must not match
        assertNull(map.get("123"));
    }
}
