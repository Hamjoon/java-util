package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_clear_9_SBTest {

    @Test
    public void testClear() {
        // Create a map and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify initial state
        assertEquals("Map should contain three entries before clear", 3, map.size());
        assertFalse("Map should not be empty before clear", map.isEmpty());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // Clear the map
        map.clear();

        // Verify that the map is empty after clear
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertEquals("Size should be zero after clear", 0, map.size());
        assertNull("Getting any key after clear should return null", map.get("one"));
        assertNull("Getting any key after clear should return null", map.get("two"));
        assertNull("Getting any key after clear should return null", map.get("three"));

        // Clear again on an already empty map (should be a no‑op and not throw)
        map.clear();
        assertTrue("Map should remain empty after second clear", map.isEmpty());
        assertEquals("Size should still be zero after second clear", 0, map.size());

        // Ensure the map can be reused after clear
        map.put("four", 4);
        assertEquals("Map should contain one entry after reuse", 1, map.size());
        assertEquals(Integer.valueOf(4), map.get("four"));
        assertFalse("Map should not be empty after adding new entry", map.isEmpty());
    }
}
