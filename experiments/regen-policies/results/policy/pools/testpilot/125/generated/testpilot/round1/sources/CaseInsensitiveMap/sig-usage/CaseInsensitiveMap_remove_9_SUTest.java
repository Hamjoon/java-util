package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_9_SUTest {

    @Test
    public void testRemove() {
        // Create a case‑insensitive map and populate it with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("KEYTWO", 2);
        map.put("ThReE", 3);

        // Verify initial size
        assertEquals(3, map.size());

        // Remove using a different case – should succeed and return the previous value
        Integer removedValue = map.remove("keyone");
        assertEquals(Integer.valueOf(1), removedValue);
        // The key should no longer be present, regardless of case
        assertFalse(map.containsKey("KeyOne"));
        assertFalse(map.containsKey("KEYONE"));
        assertFalse(map.containsKey("keyone"));

        // Remove another entry with mixed case
        removedValue = map.remove("keYtWo");
        assertEquals(Integer.valueOf(2), removedValue);
        assertFalse(map.containsKey("KEYTWO"));
        assertFalse(map.containsKey("keytwo"));

        // The map should now contain only the third entry
        assertEquals(1, map.size());
        assertTrue(map.containsKey("THREE"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // Removing a non‑existent key should return null and leave the map unchanged
        removedValue = map.remove("nonexistent");
        assertNull(removedValue);
        assertEquals(1, map.size());

        // Removing the last entry
        removedValue = map.remove("THREE");
        assertEquals(Integer.valueOf(3), removedValue);
        assertTrue(map.isEmpty());
    }
}
