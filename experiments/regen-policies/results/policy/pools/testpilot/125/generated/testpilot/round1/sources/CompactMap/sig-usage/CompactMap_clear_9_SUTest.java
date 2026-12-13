package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_clear_9_SUTest {

    @Test
    public void testClear() {
        // Populate a map and verify its state before clear
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        assertEquals("Map should contain 2 entries before clear", 2, map.size());
        assertFalse("Map should not be empty before clear", map.isEmpty());

        // Clear the map
        map.clear();

        // Verify that the map is empty after clear
        assertEquals("Map size should be 0 after clear", 0, map.size());
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertNull("Getting a removed key should return null", map.get("a"));
        assertNull("Getting a removed key should return null", map.get("b"));

        // Verify that the map can be reused after clear
        map.put("c", 3);
        assertEquals("Map should contain 1 entry after re‑adding", 1, map.size());
        assertEquals("Re‑added value should be retrievable", Integer.valueOf(3), map.get("c"));

        // Clear an already empty map – should remain empty and not throw
        CompactMap<String, Integer> emptyMap = new CompactMap<>();
        emptyMap.clear();
        assertTrue("Clearing an already empty map should leave it empty", emptyMap.isEmpty());
        assertEquals("Empty map size should still be 0", 0, emptyMap.size());
    }
}
