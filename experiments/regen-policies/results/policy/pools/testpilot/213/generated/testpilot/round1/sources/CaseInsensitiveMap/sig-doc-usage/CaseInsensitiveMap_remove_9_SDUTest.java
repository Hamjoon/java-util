package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_9_SDUTest {

    @Test
    public void testRemove() {
        // Create a case‑insensitive map and populate it with keys of varying case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("KEYTWO", 2);
        map.put("keyThree", 3);

        // Remove using a different case – should succeed and return the previous value
        Integer removed = map.remove("keyone");
        assertEquals(Integer.valueOf(1), removed);
        // The key should no longer be present, regardless of case
        assertFalse(map.containsKey("KEYONE"));
        assertFalse(map.containsKey("keyone"));
        // Size should have decreased
        assertEquals(2, map.size());

        // Removing a non‑existent key should return null and leave the map unchanged
        assertNull(map.remove("doesNotExist"));
        assertEquals(2, map.size());

        // Remove another entry with a different case
        removed = map.remove("keytwo");
        assertEquals(Integer.valueOf(2), removed);
        assertFalse(map.containsKey("KEYTWO"));
        assertEquals(1, map.size());

        // Verify the remaining entry is still accessible case‑insensitively
        assertTrue(map.containsKey("KEYTHREE"));
        assertEquals(Integer.valueOf(3), map.get("keythree"));
        assertEquals(Integer.valueOf(3), map.get("KEYTHREE"));

        // Finally, remove the last entry and ensure the map is empty
        removed = map.remove("KEYTHREE");
        assertEquals(Integer.valueOf(3), removed);
        assertTrue(map.isEmpty());
    }
}
