package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_21_SDUTest {

    @Test
    public void testReplace() {
        // Create a case‑insensitive map and add an entry with mixed‑case key
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("TeStKey", "initial");

        // Replace using a different case – should succeed and return the old value
        String oldValue = map.replace("testkey", "replaced");
        assertEquals("initial", oldValue);
        assertEquals("replaced", map.get("TESTKEY")); // retrieval is also case‑insensitive

        // Replace the existing entry with a null value – old value should be returned
        String oldValue2 = map.replace("TESTKEY", null);
        assertEquals("replaced", oldValue2);
        assertNull(map.get("testkey")); // value is now null

        // Attempt to replace a non‑existent key – should return null and not add the key
        String oldValue3 = map.replace("nonexistent", "value");
        assertNull(oldValue3);
        assertFalse(map.containsKey("nonexistent"));
    }
}
