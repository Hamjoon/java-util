package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_isEmpty_2_SUTest {

    @Test
    public void testIsEmpty() {
        // Create an empty CompactMap and verify isEmpty() returns true
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("Newly created CompactMap should be empty", map.isEmpty());

        // Add a single entry and verify isEmpty() returns false
        map.put("one", 1);
        assertFalse("CompactMap with one entry should not be empty", map.isEmpty());

        // Remove the entry and verify it becomes empty again
        map.remove("one");
        assertTrue("CompactMap should be empty after removing the only entry", map.isEmpty());

        // Add multiple entries, clear the map, and verify emptiness
        map.put("a", 10);
        map.put("b", 20);
        map.put("c", 30);
        assertFalse("CompactMap with multiple entries should not be empty", map.isEmpty());

        map.clear();
        assertTrue("CompactMap should be empty after clear()", map.isEmpty());
    }
}
