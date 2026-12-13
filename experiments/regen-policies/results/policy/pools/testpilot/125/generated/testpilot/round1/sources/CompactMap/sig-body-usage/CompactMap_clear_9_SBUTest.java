package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_clear_9_SBUTest {

    @Test
    public void testClear() {
        // Create a new CompactMap and verify it starts empty
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("Map should be empty initially", map.isEmpty());
        assertEquals("Initial size should be 0", 0, map.size());

        // Populate the map with several entries
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Size after inserts should be 3", 3, map.size());
        assertFalse("Map should not be empty after inserts", map.isEmpty());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertTrue(map.containsKey("two"));
        assertTrue(map.containsValue(3));

        // Clear the map
        map.clear();

        // Verify that the map is empty again and all previous data is gone
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertEquals("Size should be 0 after clear()", 0, map.size());
        assertNull("Getting a previous key should return null", map.get("one"));
        assertFalse("containsKey should be false after clear()", map.containsKey("two"));
        assertFalse("containsValue should be false after clear()", map.containsValue(3));

        // Ensure the map can be reused after being cleared
        map.put("four", 4);
        assertEquals("Size should be 1 after re‑adding an entry", 1, map.size());
        assertEquals(Integer.valueOf(4), map.get("four"));
    }
}
