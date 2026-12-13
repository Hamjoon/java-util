package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_get_6_SBTest {

    @Test
    public void testGet() {
        // Create a map that can hold any type of key (String or non‑String)
        CaseInsensitiveMap<Object, Integer> map = new CaseInsensitiveMap<>();

        // Populate with case‑variant string keys
        map.put("KeyOne", 1);
        map.put("KEYTWO", 2);
        map.put("keyThree", 3);

        // Populate with a non‑String key
        Integer nonStringKey = 42;
        map.put(nonStringKey, 100);

        // Retrieval using different casings – should be case‑insensitive
        assertEquals(Integer.valueOf(1), map.get("keyone"));
        assertEquals(Integer.valueOf(2), map.get("keytwo"));
        assertEquals(Integer.valueOf(3), map.get("KEYTHREE"));

        // Retrieval of the non‑String key – should be exact match
        assertEquals(Integer.valueOf(100), map.get(nonStringKey));

        // Missing key returns null
        assertNull(map.get("doesNotExist"));

        // Null key should also return null (no NPE)
        assertNull(map.get(null));
    }
}
