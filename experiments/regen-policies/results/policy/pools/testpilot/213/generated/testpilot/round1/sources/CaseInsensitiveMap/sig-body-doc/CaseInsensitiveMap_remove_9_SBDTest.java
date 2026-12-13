package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_9_SBDTest {

    @Test
    public void testRemove() {
        // Create a case‑insensitive map and populate it with keys of varying case
        CaseInsensitiveMap<String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");
        map.put("KEYTWO", "value2");
        map.put("keyThree", "value3");

        // Remove using a different case – should succeed and return the associated value
        String removed = map.remove("keyone");
        assertEquals("value1", removed);
        assertFalse(map.containsKey("KEYONE"));
        assertEquals(2, map.size());

        // Remove another entry with a different case
        removed = map.remove("keytwo");
        assertEquals("value2", removed);
        assertFalse(map.containsKey("keytwo"));
        assertEquals(1, map.size());

        // Attempt to remove a non‑existent key – should return null and leave the map unchanged
        removed = map.remove("nonexistent");
        assertNull(removed);
        assertEquals(1, map.size());

        // Remove the final entry using the original case
        removed = map.remove("keyThree");
        assertEquals("value3", removed);
        assertTrue(map.isEmpty());

        // Removing a null key should return null and not affect the map
        map.put("Another", "value");
        removed = map.remove(null);
        assertNull(removed);
        assertEquals(1, map.size());
    }
}
