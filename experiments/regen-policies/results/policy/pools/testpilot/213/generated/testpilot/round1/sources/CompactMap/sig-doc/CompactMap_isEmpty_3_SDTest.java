package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_isEmpty_3_SDTest {

    @Test
    public void testIsEmpty() {
        // Create an empty CompactMap and verify isEmpty() returns true
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("Newly created map should be empty", map.isEmpty());

        // Add a key/value pair and verify isEmpty() returns false
        map.put("one", 1);
        assertFalse("Map with one entry should not be empty", map.isEmpty());

        // Remove the entry and verify the map is empty again
        map.remove("one");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());

        // Add multiple entries, clear the map, and verify isEmpty() returns true
        map.put("a", 10);
        map.put("b", 20);
        map.put("c", 30);
        assertFalse("Map with multiple entries should not be empty", map.isEmpty());

        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
    }
}
