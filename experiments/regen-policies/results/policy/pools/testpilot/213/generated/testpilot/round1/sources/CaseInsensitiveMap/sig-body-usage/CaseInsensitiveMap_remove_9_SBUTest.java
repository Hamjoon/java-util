package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_9_SBUTest {

    @Test
    public void testRemove() {
        // Arrange: create a case‑insensitive map and populate it with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("ThReE", 3);

        // Act & Assert: remove using a different case and verify the returned value
        Integer removed = map.remove("one"); // lower‑case key
        assertEquals("Removed value should be the one associated with key \"One\"", Integer.valueOf(1), removed);
        assertFalse("Map should no longer contain key \"One\" (any case)", map.containsKey("ONE"));
        assertFalse("Map should no longer contain key \"One\" (any case)", map.containsKey("One"));

        // Remove another entry using mixed case
        removed = map.remove("two"); // lower‑case key
        assertEquals(Integer.valueOf(2), removed);
        assertFalse(map.containsKey("TWO"));

        // Removing a key that does not exist should return null and leave map unchanged
        removed = map.remove("four");
        assertNull("Removing a non‑existent key should return null", removed);
        assertEquals("Map size should remain unchanged after removing non‑existent key", 1, map.size());

        // Removing with null key should also return null (no NPE)
        removed = map.remove(null);
        assertNull("Removing with a null key should return null", removed);
        assertEquals("Map size should still be 1 after null removal attempt", 1, map.size());

        // Finally, remove the last entry and verify the map becomes empty
        removed = map.remove("THREE"); // upper‑case key
        assertEquals(Integer.valueOf(3), removed);
        assertTrue("Map should be empty after removing the last entry", map.isEmpty());
    }
}
