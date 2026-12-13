package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_size_1_SUTest {

    @Test
    public void testSize() {
        // Create an empty CompactMap and verify its initial size
        CompactMap<String, Integer> map = new CompactMap<>();
        assertEquals("Initial size should be 0", 0, map.size());

        // Add a single entry and verify size increments
        map.put("one", 1);
        assertEquals("Size should be 1 after adding one entry", 1, map.size());

        // Add multiple entries and verify cumulative size
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Size should be 3 after adding three entries", 3, map.size());

        // Remove an entry and verify size decrements
        map.remove("two");
        assertEquals("Size should be 2 after removing one entry", 2, map.size());

        // Clear the map and verify size returns to zero
        map.clear();
        assertEquals("Size should be 0 after clearing the map", 0, map.size());
    }
}
