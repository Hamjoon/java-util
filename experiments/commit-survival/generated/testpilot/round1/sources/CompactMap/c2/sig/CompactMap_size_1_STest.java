package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_size_1_STest {

    @Test
    public void testSize() {
        // Create an empty CompactMap and verify its initial size
        CompactMap<String, Integer> map = new CompactMap<>();
        assertEquals("Initial size should be 0", 0, map.size());

        // Add two entries and verify the size updates correctly
        map.put("one", 1);
        map.put("two", 2);
        assertEquals("Size after adding two entries should be 2", 2, map.size());

        // Remove one entry and verify the size decreases
        map.remove("one");
        assertEquals("Size after removing one entry should be 1", 1, map.size());

        // Clear the map and verify the size returns to 0
        map.clear();
        assertEquals("Size after clear should be 0", 0, map.size());
    }
}
