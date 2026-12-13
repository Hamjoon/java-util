package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_clear_9_SBDUTest {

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
        assertEquals("Size after puts should be 3", 3, map.size());
        assertFalse("Map should not be empty after puts", map.isEmpty());
        assertEquals("Value for key 'two' should be 2", Integer.valueOf(2), map.get("two"));

        // Clear the map and verify it is empty again
        map.clear();
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertEquals("Size after clear should be 0", 0, map.size());
        assertNull("Key 'one' should return null after clear", map.get("one"));
        assertNull("Key 'two' should return null after clear", map.get("two"));
        assertNull("Key 'three' should return null after clear", map.get("three"));

        // Clearing an already empty map should leave it unchanged
        map.clear();
        assertTrue("Map should remain empty after second clear", map.isEmpty());
        assertEquals("Size should still be 0 after second clear", 0, map.size());

        // Verify the map can be reused after being cleared
        map.put("four", 4);
        assertEquals("Size after re‑adding should be 1", 1, map.size());
        assertEquals("Value for key 'four' should be 4", Integer.valueOf(4), map.get("four"));
    }
}
