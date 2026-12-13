package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_7_STest {

    @Test
    public void testRemove() {
        // Create a case‑insensitive map and populate it with mixed‑case keys
        CaseInsensitiveMap<String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "Value1");
        map.put("KEYTWO", "Value2");
        map.put("keyThree", "Value3");

        // Remove using a different case – should succeed and return the previous value
        String removed = map.remove("keyone");
        assertEquals("Value1", removed);
        assertFalse(map.containsKey("KeyOne"));
        assertFalse(map.containsKey("keyone"));
        assertEquals(2, map.size());

        // Attempt to remove a key that is not present – should return null and leave the map unchanged
        String notRemoved = map.remove("nonexistent");
        assertNull(notRemoved);
        assertEquals(2, map.size());

        // Remove another entry using a case variation
        String removedTwo = map.remove("keytwo");
        assertEquals("Value2", removedTwo);
        assertFalse(map.containsKey("KEYTWO"));
        assertEquals(1, map.size());

        // Verify the remaining entry is still accessible regardless of case
        assertEquals("Value3", map.get("KEYTHREE"));
        assertEquals("Value3", map.get("keythree"));
    }
}
