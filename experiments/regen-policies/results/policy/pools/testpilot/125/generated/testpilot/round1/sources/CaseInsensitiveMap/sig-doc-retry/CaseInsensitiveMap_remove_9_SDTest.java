package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_9_SDTest {

    @Test
    public void testRemove() {
        // Create a case‑insensitive map and populate it with mixed‑case keys
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "Value1");
        map.put("keyTwo", "Value2");
        map.put("KEYTHREE", "Value3");

        // Remove a key using a different case – should succeed and return the old value
        String removed = map.remove("kEyOnE");
        assertEquals("Value1", removed);
        assertFalse("Key should no longer be present (any case)", map.containsKey("keyone"));
        assertEquals(2, map.size());

        // Removing a non‑existent key must return null and leave the map unchanged
        assertNull("Removing unknown key should return null", map.remove("nonexistent"));
        assertEquals(2, map.size());

        // Remove another entry with a different case
        String removed2 = map.remove("KEYtwo");
        assertEquals("Value2", removed2);
        assertFalse("Key should be gone after removal", map.containsKey("KEYTWO"));
        assertEquals(1, map.size());

        // Verify the remaining entry is still accessible case‑insensitively
        assertEquals("Value3", map.get("keythree"));
    }
}
