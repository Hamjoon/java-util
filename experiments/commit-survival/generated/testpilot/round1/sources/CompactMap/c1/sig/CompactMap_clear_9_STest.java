package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_clear_9_STest {

    @Test
    public void testClear() {
        // Create a CompactMap and populate it with several entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify the map contains the expected entries
        assertEquals("Initial size should be 3", 3, map.size());
        assertTrue("Map should contain key 'one'", map.containsKey("one"));
        assertTrue("Map should contain key 'two'", map.containsKey("two"));
        assertTrue("Map should contain key 'three'", map.containsKey("three"));
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // Clear the map
        map.clear();

        // After clear the map must be empty
        assertEquals("Size after clear should be 0", 0, map.size());
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertFalse("Map should not contain any previous keys", map.containsKey("one"));
        assertNull("Getting a previous key should return null", map.get("two"));

        // Verify that the map can be reused after clear
        map.put("four", 4);
        assertEquals("Size after adding one entry should be 1", 1, map.size());
        assertTrue("Map should contain the new key 'four'", map.containsKey("four"));
        assertEquals(Integer.valueOf(4), map.get("four"));

        // Clear an already empty map (idempotent operation)
        map.clear();
        map.clear(); // second clear should not throw or change state
        assertEquals("Size after double clear should remain 0", 0, map.size());
        assertTrue("Map should still be empty after double clear", map.isEmpty());
    }
}
