package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_clear_13_STest {

    @Test
    public void testClear() {
        // Arrange: create a CaseInsensitiveMap and populate it with several entries
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("three", 3);
        map.put("FoUr", 4);

        // Pre‑condition checks
        assertEquals("Map should contain 4 entries before clear", 4, map.size());
        assertFalse("Map should not be empty before clear", map.isEmpty());
        assertEquals(Integer.valueOf(1), map.get("one"));   // case‑insensitive get
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("THREE"));
        assertEquals(Integer.valueOf(4), map.get("four"));

        // Act: clear the map
        map.clear();

        // Assert: map is empty and all look‑ups return null
        assertEquals("Map should contain 0 entries after clear", 0, map.size());
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertNull("Lookup after clear should return null (different case)", map.get("ONE"));
        assertNull("Lookup after clear should return null (original case)", map.get("TWO"));
        assertNull("Lookup after clear should return null (mixed case)", map.get("ThReE"));
        assertNull("Lookup after clear should return null (lower case)", map.get("four"));

        // Additional sanity: map can be reused after clear
        map.put("newKey", 99);
        assertEquals("Map should contain the newly added entry after clear", 1, map.size());
        assertEquals(Integer.valueOf(99), map.get("NEWKEY"));
    }
}
