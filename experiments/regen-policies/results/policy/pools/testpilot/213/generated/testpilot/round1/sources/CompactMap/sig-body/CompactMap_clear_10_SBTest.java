package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_clear_10_SBTest {

    @Test
    public void testClear() {
        // Create a new CompactMap and verify it starts empty
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("Map should be empty initially", map.isEmpty());
        assertEquals("Initial size should be 0", 0, map.size());

        // Populate the map
        map.put("a", 1);
        map.put("b", 2);
        assertEquals("Size after two puts should be 2", 2, map.size());
        assertEquals("Value for key 'a' should be 1", Integer.valueOf(1), map.get("a"));
        assertEquals("Value for key 'b' should be 2", Integer.valueOf(2), map.get("b"));

        // Clear the map and verify it is empty again
        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertEquals("Size after clear() should be 0", 0, map.size());
        assertNull("Getting a removed key should return null", map.get("a"));
        assertNull("Getting a removed key should return null", map.get("b"));

        // Ensure the map can be reused after clear()
        map.put("c", 3);
        assertEquals("Size after re‑adding should be 1", 1, map.size());
        assertEquals("Value for key 'c' should be 3", Integer.valueOf(3), map.get("c"));
    }
}
