package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_size_2_SUTest {

    @Test
    public void testSize() {
        // Create an empty CompactMap and verify initial size
        CompactMap<String, Integer> map = new CompactMap<>();
        assertEquals("Initial size should be 0", 0, map.size());

        // Add a single entry and verify size increments
        map.put("one", 1);
        assertEquals("Size should be 1 after one put", 1, map.size());

        // Add a second entry and verify size increments again
        map.put("two", 2);
        assertEquals("Size should be 2 after two puts", 2, map.size());

        // Remove an existing key and verify size decrements
        map.remove("one");
        assertEquals("Size should be 1 after removing one entry", 1, map.size());

        // Clear the map and verify size returns to zero
        map.clear();
        assertEquals("Size should be 0 after clear", 0, map.size());
    }
}
