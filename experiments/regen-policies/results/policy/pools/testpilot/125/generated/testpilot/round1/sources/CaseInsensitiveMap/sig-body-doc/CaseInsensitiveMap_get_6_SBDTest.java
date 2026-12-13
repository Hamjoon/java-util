package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_get_6_SBDTest {

    @Test
    public void testGet() {
        // Create a CaseInsensitiveMap and populate it with mixed‑type keys
        CaseInsensitiveMap<Object, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);          // String key (mixed case)
        map.put("KEYTWO", 2);          // Upper‑case String key
        map.put(3, 3);                 // Non‑String key (Integer)

        // --- String keys should be case‑insensitive -----------------
        assertEquals("Retrieving with exact case should work", Integer.valueOf(1), map.get("KeyOne"));
        assertEquals("Retrieving with different case should work", Integer.valueOf(1), map.get("keyone"));
        assertEquals("Retrieving with mixed case should work", Integer.valueOf(1), map.get("KeYoNe"));

        assertEquals("Upper‑case key retrieved with lower case", Integer.valueOf(2), map.get("keytwo"));
        assertEquals("Mixed case retrieval works", Integer.valueOf(2), map.get("KeYtWo"));

        // --- Non‑String keys should be handled verbatim -----------------
        assertEquals("Integer key should be retrieved exactly", Integer.valueOf(3), map.get(3));
        assertNull("String \"3\" is not the same as Integer 3", map.get("3"));

        // --- Null handling ------------------------------------------------
        assertNull("Null key should return null (no entry)", map.get(null));
    }
}
