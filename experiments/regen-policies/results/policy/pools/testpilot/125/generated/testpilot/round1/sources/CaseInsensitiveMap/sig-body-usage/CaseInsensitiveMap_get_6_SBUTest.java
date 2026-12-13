package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class CaseInsensitiveMap_get_6_SBUTest {

    @Test
    public void testGet() {
        // Prepare a map with mixed‑case string keys and a non‑string key
        Map<Object, Object> backing = new HashMap<>();
        CaseInsensitiveMap<Object, Object> map = new CaseInsensitiveMap<>(backing);

        // String keys – should be case‑insensitive
        map.put("KeyOne", "ValueOne");
        map.put("KEYTWO", 42);
        map.put("kEyThReE", true);

        // Non‑string key – should be handled normally (case‑sensitive, exact match)
        map.put(100, "Hundred");

        // Verify case‑insensitive retrieval for string keys
        assertEquals("ValueOne", map.get("keyone"));
        assertEquals("ValueOne", map.get("KEYONE"));
        assertEquals("ValueOne", map.get("KeYOnE"));

        assertEquals(42, map.get("keytwo"));
        assertEquals(42, map.get("KEYTWO"));
        assertEquals(42, map.get("KeYtWo"));

        assertEquals(true, map.get("keythree"));
        assertEquals(true, map.get("KEYTHREE"));
        assertEquals(true, map.get("KeYtHrEe"));

        // Verify that a different string that was not inserted returns null
        assertNull(map.get("nonexistent"));

        // Verify non‑string key behavior (exact match only)
        assertEquals("Hundred", map.get(100));
        assertNull(map.get("100")); // different type, should not match
        assertNull(map.get(101));   // different key, should not match

        // Verify that passing a non‑String object that is not present returns null
        assertNull(map.get(new Object()));
    }
}
