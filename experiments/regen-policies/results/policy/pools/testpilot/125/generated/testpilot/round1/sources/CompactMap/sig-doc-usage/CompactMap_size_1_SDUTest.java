package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_size_1_SDUTest {

    @Test
    public void testSize() {
        // Create an empty CompactMap and verify its size is zero
        CompactMap<String, Integer> map = new CompactMap<>();
        assertEquals("Empty map should have size 0", 0, map.size());

        // Add a single entry and verify size increments to 1
        map.put("one", 1);
        assertEquals("Map should have size 1 after one put", 1, map.size());

        // Add multiple entries and verify size reflects the total number of mappings
        map.put("two", 2);
        map.put("three", 3);
        map.put("four", 4);
        assertEquals("Map should have size 4 after adding three more entries", 4, map.size());

        // Remove an entry and verify size decrements
        map.remove("two");
        assertEquals("Map should have size 3 after removing one entry", 3, map.size());

        // Clear the map and verify size returns to zero
        map.clear();
        assertEquals("Map should have size 0 after clear()", 0, map.size());
    }
}
